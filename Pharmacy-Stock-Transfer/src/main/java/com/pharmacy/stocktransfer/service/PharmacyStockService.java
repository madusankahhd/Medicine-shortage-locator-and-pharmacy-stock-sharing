
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.PharmacyStock;
import com.pharmacy.stocktransfer.repository.PharmacyStockRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PharmacyStockService {

    private final PharmacyStockRepository repository;
    private final StockTransactionService transactionService;

    public PharmacyStockService(
            PharmacyStockRepository repository,
            StockTransactionService transactionService) {

        this.repository = repository;
        this.transactionService = transactionService;
    }

    // Add new pharmacy stock
    @Transactional
    public PharmacyStock addStock(PharmacyStock stock) {

        PharmacyStock savedStock = repository.save(stock);

        transactionService.recordTransaction(
                savedStock.getPharmacyId(),
                savedStock.getMedicineId(),
                null,
                savedStock.getStockId(),
                "IN",
                savedStock.getTotalQuantity()
        );

        return savedStock;
    }

    // Add stock received through a completed transfer
    @Transactional
    public PharmacyStock addReceivedStock(
            PharmacyStock stock,
            Integer transferId) {

        PharmacyStock savedStock = repository.save(stock);

        transactionService.recordTransaction(
                savedStock.getPharmacyId(),
                savedStock.getMedicineId(),
                transferId,
                savedStock.getStockId(),
                "IN",
                savedStock.getTotalQuantity()
        );

        return savedStock;
    }

    // Get all pharmacy stock records
    public List<PharmacyStock> getAllStock() {
        return repository.findAll();
    }

    // Get stock by ID
    public Optional<PharmacyStock> getStockById(Integer id) {
        return repository.findById(id);
    }

    // Get stock by ID or throw an error
    public PharmacyStock getStockByIdOrThrow(Integer stockId) {
        return repository.findById(stockId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Stock batch not found"));
    }

    // Update existing stock
    public PharmacyStock updateStock(
            Integer id,
            PharmacyStock updatedStock) {

        PharmacyStock existingStock = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Stock not found"));

        existingStock.setPharmacyId(updatedStock.getPharmacyId());
        existingStock.setMedicineId(updatedStock.getMedicineId());
        existingStock.setBatchNumber(updatedStock.getBatchNumber());
        existingStock.setTotalQuantity(updatedStock.getTotalQuantity());
        existingStock.setReservedQuantity(updatedStock.getReservedQuantity());
        existingStock.setExpiryDate(updatedStock.getExpiryDate());
        existingStock.setAvailableForSharing(
                updatedStock.getAvailableForSharing());

        return repository.save(existingStock);
    }

    // Delete stock
    public void deleteStock(Integer id) {
        repository.deleteById(id);
    }

    // Check availability using the single-batch rule
    public boolean checkStockAvailability(
            Integer pharmacyId,
            Integer medicineId,
            Integer requestedQuantity) {

        if (requestedQuantity == null || requestedQuantity <= 0) {
            return false;
        }

        return getEligibleBatches(pharmacyId, medicineId)
                .stream()
                .anyMatch(stock ->
                        stock.getTotalQuantity()
                                - stock.getReservedQuantity()
                                >= requestedQuantity);
    }

    // Reserve stock using FEFO
    @Transactional
    public PharmacyStock reserveStock(
            Integer pharmacyId,
            Integer medicineId,
            Integer requestedQuantity) {

        if (requestedQuantity == null || requestedQuantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid requested quantity");
        }

        List<PharmacyStock> batches =
                getEligibleBatches(pharmacyId, medicineId);

        for (PharmacyStock stock : batches) {

            int availableQuantity =
                    stock.getTotalQuantity() - stock.getReservedQuantity();

            if (availableQuantity >= requestedQuantity) {

                stock.setReservedQuantity(
                        stock.getReservedQuantity() + requestedQuantity);

                PharmacyStock savedStock = repository.save(stock);

                transactionService.recordTransaction(
                        savedStock.getPharmacyId(),
                        savedStock.getMedicineId(),
                        null,
                        savedStock.getStockId(),
                        "OUT",
                        requestedQuantity
                );

                return savedStock;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Insufficient stock: no single eligible batch has enough available quantity");
    }

    // Complete transfer from the exact reserved batch
    @Transactional
    public PharmacyStock completeReservedTransfer(
            Integer stockId,
            Integer quantity) {

        PharmacyStock stock = getStockByIdOrThrow(stockId);

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid transfer quantity");
        }

        if (stock.getReservedQuantity() < quantity
                || stock.getTotalQuantity() < quantity) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient reserved or total stock");
        }

        stock.setTotalQuantity(
                stock.getTotalQuantity() - quantity);

        stock.setReservedQuantity(
                stock.getReservedQuantity() - quantity);

        return repository.save(stock);
    }

    // Release reserved stock from the exact batch
    @Transactional
    public PharmacyStock releaseReservedStock(
            Integer stockId,
            Integer quantity) {

        PharmacyStock stock = getStockByIdOrThrow(stockId);

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid release quantity");
        }

        if (stock.getReservedQuantity() < quantity) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient reserved stock");
        }

        stock.setReservedQuantity(
                stock.getReservedQuantity() - quantity);

        PharmacyStock savedStock = repository.save(stock);

        transactionService.recordTransaction(
                savedStock.getPharmacyId(),
                savedStock.getMedicineId(),
                null,
                savedStock.getStockId(),
                "IN",
                quantity
        );

        return savedStock;
    }

    // Get eligible batches ordered by earliest expiry date
    private List<PharmacyStock> getEligibleBatches(
            Integer pharmacyId,
            Integer medicineId) {

        return repository
                .findByPharmacyIdAndMedicineIdOrderByExpiryDateAsc(
                        pharmacyId,
                        medicineId)
                .stream()
                .filter(stock ->
                        Boolean.TRUE.equals(stock.getAvailableForSharing()))
                .filter(stock ->
                        stock.getExpiryDate() == null
                                || !stock.getExpiryDate()
                                .isBefore(LocalDate.now()))
                .sorted(Comparator.comparing(
                        PharmacyStock::getExpiryDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
}
