package com.pharmacy.stock.repository;

import com.pharmacy.stock.entity.StockHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StockHistoryRepository extends MongoRepository<StockHistory, String> {
    List<StockHistory> findByStockIdOrderByTimestampDesc(String stockId);
}
