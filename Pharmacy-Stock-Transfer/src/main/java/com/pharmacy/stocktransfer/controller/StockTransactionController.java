
package com.pharmacy.stocktransfer.controller;

import com.pharmacy.stocktransfer.entity.StockTransaction;
import com.pharmacy.stocktransfer.service.StockTransactionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-transactions")
@CrossOrigin
public class StockTransactionController {

    private final StockTransactionService transactionService;

    public StockTransactionController(
            StockTransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Get all stock transactions
    @GetMapping
    public ResponseEntity<List<StockTransaction>> getAllTransactions() {
        return ResponseEntity.ok(
                transactionService.getAllTransactions());
    }

    // Get transactions by pharmacy
    @GetMapping("/pharmacy/{pharmacyId}")
    public ResponseEntity<List<StockTransaction>>
    getTransactionsByPharmacy(@PathVariable Integer pharmacyId) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByPharmacy(pharmacyId));
    }

    // Get transactions by medicine
    @GetMapping("/medicine/{medicineId}")
    public ResponseEntity<List<StockTransaction>>
    getTransactionsByMedicine(@PathVariable Integer medicineId) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByMedicine(medicineId));
    }

    // Get transactions by stock
    @GetMapping("/stock/{stockId}")
    public ResponseEntity<List<StockTransaction>>
    getTransactionsByStock(@PathVariable Integer stockId) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByStock(stockId));
    }

    // Get transactions by transfer
    @GetMapping("/transfer/{transferId}")
    public ResponseEntity<List<StockTransaction>>
    getTransactionsByTransfer(@PathVariable Integer transferId) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByTransfer(transferId));
    }

    // Get transactions by type
    @GetMapping("/type/{transactionType}")
    public ResponseEntity<List<StockTransaction>>
    getTransactionsByType(@PathVariable String transactionType) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByType(
                        transactionType.toUpperCase()));
    }
}
