package com.pharmacy.stock.repository;

import com.pharmacy.stock.entity.StockAlert;
import com.pharmacy.stock.entity.StockStatus;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface StockRepository extends MongoRepository<StockAlert.Stock, String> {
    List<StockAlert.Stock> findByPharmacyId(String pharmacyId);
    List<StockAlert.Stock> findByMedicineId(String medicineId);
    List<StockAlert.Stock> findByStatusIn(Collection<StockStatus> statuses);
    List<StockAlert.Stock> findByPharmacyIdAndStatusIn(String pharmacyId, Collection<StockStatus> statuses);
    List<StockAlert.Stock> findByExpiryDateBetween(LocalDate from, LocalDate to);
    boolean existsByPharmacyIdAndMedicineIdAndBatchNumber(String pharmacyId, String medicineId, String batchNumber);
}
