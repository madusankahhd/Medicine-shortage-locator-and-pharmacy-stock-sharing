
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.PharmacyStock;
import com.pharmacy.stocktransfer.repository.PharmacyStockRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PharmacyStockService {

    private final PharmacyStockRepository repository;

    public PharmacyStockService(PharmacyStockRepository repository) {
        this.repository = repository;
    }

    // Add new pharmacy stock
    public PharmacyStock addStock(PharmacyStock stock) {
        return repository.save(stock);
    }

    // Get all pharmacy stock records
    public List<PharmacyStock> getAllStock() {
        return repository.findAll();
    }

    // Get stock by ID
    public Optional<PharmacyStock> getStockById(Integer id) {
        return repository.findById(id);
    }

    // Update existing stock
    public PharmacyStock updateStock(Integer id, PharmacyStock updatedStock) {
        PharmacyStock existingStock = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        existingStock.setPharmacyId(updatedStock.getPharmacyId());
        existingStock.setMedicineId(updatedStock.getMedicineId());
        existingStock.setBatchNumber(updatedStock.getBatchNumber());
        existingStock.setTotalQuantity(updatedStock.getTotalQuantity());
        existingStock.setReservedQuantity(updatedStock.getReservedQuantity());
        existingStock.setExpiryDate(updatedStock.getExpiryDate());
        existingStock.setAvailableForSharing(updatedStock.getAvailableForSharing());

        return repository.save(existingStock);
    }

    // Delete stock
    public void deleteStock(Integer id) {
        repository.deleteById(id);
    }
}
