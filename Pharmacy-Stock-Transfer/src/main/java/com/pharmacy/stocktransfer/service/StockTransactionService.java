
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.StockTransaction;
import com.pharmacy.stocktransfer.repository.StockTransactionRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockTransactionService {

    private final StockTransactionRepository repository;
    private final MongoSequenceService sequenceService;

    public StockTransactionService(
            StockTransactionRepository repository,
            MongoSequenceService sequenceService) {

        this.repository = repository;
        this.sequenceService = sequenceService;
    }

    // Record a stock movement
    public StockTransaction recordTransaction(
            Integer pharmacyId,
            Integer medicineId,
            Integer transferId,
            Integer stockId,
            String transactionType,
            Integer quantity) {

        if (pharmacyId == null || medicineId == null || stockId == null) {
            throw new IllegalArgumentException(
                    "Pharmacy, medicine and stock IDs are required");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Transaction quantity must be greater than zero");
        }

        if (transactionType == null ||
                !List.of("IN", "OUT").contains(transactionType)) {
            throw new IllegalArgumentException(
                    "Transaction type must be IN or OUT");
        }

        StockTransaction transaction = new StockTransaction();

        transaction.setTransactionId(
                sequenceService.generateSequence("stock_transaction")
        );

        transaction.setPharmacyId(pharmacyId);
        transaction.setMedicineId(medicineId);
        transaction.setTransferId(transferId);
        transaction.setStockId(stockId);
        transaction.setTransactionType(transactionType);
        transaction.setQuantity(quantity);
        transaction.setTransactionDate(LocalDateTime.now());

        return repository.save(transaction);
    }

    // Get all stock transactions
    public List<StockTransaction> getAllTransactions() {
        return repository.findAll();
    }

    // Get transactions by pharmacy
    public List<StockTransaction> getTransactionsByPharmacy(
            Integer pharmacyId) {
        return repository.findByPharmacyId(pharmacyId);
    }

    // Get transactions by medicine
    public List<StockTransaction> getTransactionsByMedicine(
            Integer medicineId) {
        return repository.findByMedicineId(medicineId);
    }

    // Get transactions by stock
    public List<StockTransaction> getTransactionsByStock(
            Integer stockId) {
        return repository.findByStockId(stockId);
    }

    // Get transactions by transfer
    public List<StockTransaction> getTransactionsByTransfer(
            Integer transferId) {
        return repository.findByTransferId(transferId);
    }

    // Get transactions by type
    public List<StockTransaction> getTransactionsByType(
            String transactionType) {
        return repository.findByTransactionType(transactionType);
    }
}
