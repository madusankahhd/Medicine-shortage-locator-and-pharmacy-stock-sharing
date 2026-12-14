package com.pharmacy.stock.repository;
import com.pharmacy.stock.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StockAlertRepository extends JpaRepository<StockAlert, Long> {
    List<StockAlert> findByPharmacyIdOrderByCreatedAtDesc(Long pharmacyId);
    boolean existsByStockIdAndTypeAndResolvedFalse(Long stockId, AlertType type);
}
