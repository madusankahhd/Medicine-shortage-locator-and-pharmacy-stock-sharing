
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.PharmacyStock;
import com.pharmacy.stocktransfer.entity.StockTransaction;
import com.pharmacy.stocktransfer.repository.PharmacyStockRepository;
import com.pharmacy.stocktransfer.repository.StockTransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PharmacyStockService {

    private final PharmacyStockRepository repository;
    private final StockTransactionRepository transactionRepository;

    public PharmacyStockService(
            PharmacyStockRepository repository,
            StockTransactionRepository transactionRepository) {

        this.repository = repository;
        this.transactionRepository = transactionRepository;
    }

    // 1. Add new pharmacy stock
    @Transactional
    public PharmacyStock addStock(PharmacyStock stock) {

        stock.setActive(true);

        PharmacyStock savedStock = repository.save(stock);

        recordTransaction(
                savedStock,
                null,
                "IN",
                savedStock.getTotalQuantity()
        );

        return savedStock;
    }

    // 2. Add stock received through a transfer
    @Transactional
    public PharmacyStock addReceivedStock(
            PharmacyStock stock,
            Integer transferId) {

        Integer receivedQuantity = stock.getTotalQuantity();

        if (receivedQuantity == null || receivedQuantity <= 0) {
            throw new RuntimeException(
                    "Received quantity must be greater than zero."
            );
        }

        // Find an existing active batch with the same pharmacy,
        // medicine and batch number.
        List<PharmacyStock> existingBatches =
                repository.findByPharmacyIdAndMedicineIdAndActiveTrueOrderByExpiryDateAsc(
                        stock.getPharmacyId(),
                        stock.getMedicineId()
                );

        Optional<PharmacyStock> matchingBatch =
                existingBatches.stream()
                        .filter(existing ->
                                existing.getBatchNumber() != null
                                        && existing.getBatchNumber().equals(
                                        stock.getBatchNumber()
                                )
                        )
                        .findFirst();

        PharmacyStock savedStock;

        if (matchingBatch.isPresent()) {

            // Update the existing batch instead of inserting a duplicate.
            PharmacyStock existingStock = matchingBatch.get();

            existingStock.setTotalQuantity(
                    existingStock.getTotalQuantity() + receivedQuantity
            );

            existingStock.setAvailableForSharing(true);

            savedStock = repository.save(existingStock);

        } else {

            // No matching active batch exists, so create a new record.
            stock.setReservedQuantity(0);
            stock.setActive(true);
            stock.setAvailableForSharing(true);

            savedStock = repository.save(stock);
        }

        // Record only the quantity received in this transfer.
        recordTransaction(
                savedStock,
                transferId,
                "IN",
                receivedQuantity
        );

        return savedStock;
    }

    // 3. Get all active stock
    public List<PharmacyStock> getAllStock() {

        return repository.findByActiveTrue();
    }

    // 4. Get stock by ID
    public Optional<PharmacyStock> getStockById(Integer id) {

        return repository.findById(id)
                .filter(stock ->
                        Boolean.TRUE.equals(stock.getActive())
                );
    }

    // 5. Get active stock or throw an exception
    public PharmacyStock getStockByIdOrThrow(Integer stockId) {

        return getStockById(stockId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Active stock not found: " + stockId
                        )
                );
    }

    // 6. Update stock
    @Transactional
    public PharmacyStock updateStock(
            Integer id,
            PharmacyStock updatedStock) {

        PharmacyStock existingStock = getStockByIdOrThrow(id);

        existingStock.setPharmacyId(updatedStock.getPharmacyId());
        existingStock.setMedicineId(updatedStock.getMedicineId());
        existingStock.setBatchNumber(updatedStock.getBatchNumber());
        existingStock.setTotalQuantity(updatedStock.getTotalQuantity());
        existingStock.setReservedQuantity(updatedStock.getReservedQuantity());
        existingStock.setExpiryDate(updatedStock.getExpiryDate());

        existingStock.setAvailableForSharing(
                updatedStock.getAvailableForSharing()
        );

        return repository.save(existingStock);
    }

    // 7. Soft delete stock
    @Transactional
    public void deleteStock(Integer id) {

        PharmacyStock stock = getStockByIdOrThrow(id);

        if (stock.getReservedQuantity() != null
                && stock.getReservedQuantity() > 0) {

            throw new RuntimeException(
                    "Cannot delete stock because some quantity is reserved."
            );
        }

        stock.setActive(false);
        stock.setAvailableForSharing(false);

        repository.save(stock);
    }

    // 8. Check stock availability
    public boolean checkStockAvailability(
            Integer pharmacyId,
            Integer medicineId,
            Integer requestedQuantity) {

        if (requestedQuantity == null || requestedQuantity <= 0) {
            return false;
        }

        List<PharmacyStock> eligibleBatches =
                getEligibleBatches(pharmacyId, medicineId);

        return eligibleBatches.stream()
                .anyMatch(stock ->
                        stock.getTotalQuantity() - stock.getReservedQuantity()
                                >= requestedQuantity
                );
    }

    // 9. Reserve stock for a transfer request
    @Transactional
    public PharmacyStock reserveStock(
            Integer pharmacyId,
            Integer medicineId,
            Integer requestedQuantity) {

        if (requestedQuantity == null || requestedQuantity <= 0) {
            throw new RuntimeException(
                    "Requested quantity must be greater than zero."
            );
        }

        List<PharmacyStock> eligibleBatches =
                getEligibleBatches(pharmacyId, medicineId);

        for (PharmacyStock stock : eligibleBatches) {

            int availableQuantity =
                    stock.getTotalQuantity() - stock.getReservedQuantity();

            if (availableQuantity >= requestedQuantity) {

                stock.setReservedQuantity(
                        stock.getReservedQuantity() + requestedQuantity
                );

                PharmacyStock savedStock = repository.save(stock);

                recordTransaction(
                        savedStock,
                        null,
                        "OUT",
                        requestedQuantity
                );

                return savedStock;
            }
        }

        throw new RuntimeException(
                "Insufficient stock in a single eligible batch."
        );
    }

    // 10. Complete reserved stock transfer
    @Transactional
    public PharmacyStock completeReservedTransfer(
            Integer stockId,
            Integer quantity) {

        PharmacyStock stock = getStockByIdOrThrow(stockId);

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException(
                    "Transfer quantity must be greater than zero."
            );
        }

        if (stock.getReservedQuantity() < quantity
                || stock.getTotalQuantity() < quantity) {

            throw new RuntimeException(
                    "Invalid transfer quantity."
            );
        }

        stock.setTotalQuantity(
                stock.getTotalQuantity() - quantity
        );

        stock.setReservedQuantity(
                stock.getReservedQuantity() - quantity
        );

        return repository.save(stock);
    }

    // 11. Release reserved stock
    @Transactional
    public void releaseReservedStock(
            Integer stockId,
            Integer quantity) {

        PharmacyStock stock = getStockByIdOrThrow(stockId);

        if (quantity == null || quantity <= 0) {
            throw new RuntimeException(
                    "Release quantity must be greater than zero."
            );
        }

        if (stock.getReservedQuantity() < quantity) {
            throw new RuntimeException(
                    "Cannot release more stock than the reserved quantity."
            );
        }

        stock.setReservedQuantity(
                stock.getReservedQuantity() - quantity
        );

        PharmacyStock savedStock = repository.save(stock);

        recordTransaction(
                savedStock,
                null,
                "IN",
                quantity
        );
    }

    // 12. Get eligible stock batches using FEFO
    private List<PharmacyStock> getEligibleBatches(
            Integer pharmacyId,
            Integer medicineId) {

        return repository
                .findByPharmacyIdAndMedicineIdAndActiveTrueOrderByExpiryDateAsc(
                        pharmacyId,
                        medicineId
                )
                .stream()
                .filter(stock ->
                        Boolean.TRUE.equals(stock.getAvailableForSharing())
                )
                .filter(stock ->
                        stock.getExpiryDate() == null
                                || !stock.getExpiryDate()
                                .isBefore(LocalDate.now())
                )
                .sorted(
                        Comparator.comparing(
                                PharmacyStock::getExpiryDate,
                                Comparator.nullsLast(
                                        Comparator.naturalOrder()
                                )
                        )
                )
                .toList();
    }

    // 13. Record stock transactions
    private void recordTransaction(
            PharmacyStock stock,
            Integer transferId,
            String transactionType,
            Integer quantity) {

        StockTransaction transaction = new StockTransaction();

        transaction.setPharmacyId(stock.getPharmacyId());
        transaction.setMedicineId(stock.getMedicineId());
        transaction.setStockId(stock.getStockId());
        transaction.setTransferId(transferId);
        transaction.setTransactionType(transactionType);
        transaction.setQuantity(quantity);

        transaction.setTransactionDate(LocalDateTime.now());

        transactionRepository.save(transaction);
    }
}
