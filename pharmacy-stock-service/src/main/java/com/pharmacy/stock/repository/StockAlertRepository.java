package com.pharmacy.stock.repository;

import com.pharmacy.stock.entity.StockAlert;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StockAlertRepository extends MongoRepository<StockAlert, String> {
    List<StockAlert> findByResolvedFalseOrderByCreatedAtDesc();
    List<StockAlert> findByPharmacyIdAndResolvedFalse(String pharmacyId);
    List<StockAlert> findByStockIdAndResolvedFalse(String stockId);
}
