package com.pharmacy.stock.repository;
import com.pharmacy.stock.model.StockHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StockHistoryRepository extends JpaRepository<StockHistory, Long> {
    List<StockHistory> findByStockIdOrderByChangedAtDesc(Long stockId);
}
