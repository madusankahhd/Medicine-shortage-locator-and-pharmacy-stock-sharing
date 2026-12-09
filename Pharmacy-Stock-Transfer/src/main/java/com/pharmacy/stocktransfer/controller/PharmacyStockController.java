
package com.pharmacy.stocktransfer.controller;

import com.pharmacy.stocktransfer.entity.PharmacyStock;
import com.pharmacy.stocktransfer.service.PharmacyStockService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@RestController
@RequestMapping("/api/pharmacy-stock")
@CrossOrigin
public class PharmacyStockController {

    private final PharmacyStockService service;

    public PharmacyStockController(PharmacyStockService service) {
        this.service = service;
    }

    // Add new stock
    @PostMapping
    public PharmacyStock addStock(@RequestBody PharmacyStock stock) {
        return service.addStock(stock);
    }

    // Get all stock
    @GetMapping
    public List<PharmacyStock> getAllStock() {
        return service.getAllStock();
    }

    // Get stock by ID
    @GetMapping("/{id}")
    public ResponseEntity<PharmacyStock> getStockById(@PathVariable Integer id) {
        return service.getStockById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update stock
    @PutMapping("/{id}")
    public PharmacyStock updateStock(
            @PathVariable Integer id,
            @RequestBody PharmacyStock stock) {
        return service.updateStock(id, stock);
    }

    // Delete stock
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStock(@PathVariable Integer id) {
        service.deleteStock(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check-availability")
    public ResponseEntity<Boolean> checkStockAvailability(
            @RequestParam Integer pharmacyId,
            @RequestParam Integer medicineId,
            @RequestParam Integer requestedQuantity) {

        boolean available = service.checkStockAvailability(
                pharmacyId,
                medicineId,
                requestedQuantity
        );

        return ResponseEntity.ok(available);
    }

}


