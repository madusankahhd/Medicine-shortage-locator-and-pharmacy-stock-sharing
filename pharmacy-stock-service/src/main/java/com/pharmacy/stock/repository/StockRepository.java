package com.pharmacy.stock.repository;
import com.pharmacy.stock.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface StockRepository extends JpaRepository<Stock, Long> {
    List<Stock> findByPharmacyId(Long pharmacyId);
    List<Stock> findByMedicineId(Long medicineId);
    List<Stock> findByMedicineIdAndQuantityGreaterThan(Long medicineId, int quantity);
    Optional<Stock> findByPharmacyIdAndMedicineId(Long pharmacyId, Long medicineId);
    List<Stock> findByExpiryDateLessThanEqualAndQuantityGreaterThan(LocalDate date, int quantity);
    @Query("SELECT s FROM Stock s WHERE s.quantity <= s.lowStockThreshold ORDER BY s.quantity")
    List<Stock> findAllLowStock();
    @Query("SELECT s FROM Stock s WHERE s.quantity <= s.lowStockThreshold AND s.pharmacyId = :pharmacyId ORDER BY s.quantity")
    List<Stock> findLowStockByPharmacy(@Param("pharmacyId") Long pharmacyId);
}
