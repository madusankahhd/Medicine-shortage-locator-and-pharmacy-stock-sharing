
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

    public boolean checkStockAvailability(
            Integer pharmacyId,
            Integer medicineId,
            Integer requestedQuantity) {

        if (requestedQuantity == null || requestedQuantity <= 0) {
            return false;
        }

        return repository
                .findByPharmacyIdAndMedicineId(pharmacyId, medicineId)
                .map(stock -> {
                    if (!Boolean.TRUE.equals(stock.getAvailableForSharing())) {
                        return false;
                    }

                    int availableQuantity =
                            stock.getTotalQuantity() - stock.getReservedQuantity();

                    return availableQuantity >= requestedQuantity;
                })
                .orElse(false);
    }

    public PharmacyStock reserveStock(
            Integer pharmacyId,
            Integer medicineId,
            Integer requestedQuantity) {

        if (requestedQuantity == null || requestedQuantity <= 0) {
            throw new RuntimeException("Invalid requested quantity");
        }

        PharmacyStock stock = repository
                .findByPharmacyIdAndMedicineId(pharmacyId, medicineId)
                .orElseThrow(() -> new RuntimeException("Stock not found"));

        if (!Boolean.TRUE.equals(stock.getAvailableForSharing())) {
            throw new RuntimeException("Stock is not available for sharing");
        }

        int availableQuantity =
                stock.getTotalQuantity() - stock.getReservedQuantity();

        if (availableQuantity < requestedQuantity) {
            throw new RuntimeException("Insufficient stock available");
        }

        stock.setReservedQuantity(
                stock.getReservedQuantity() + requestedQuantity
        );

        return repository.save(stock);
    }

}


}
