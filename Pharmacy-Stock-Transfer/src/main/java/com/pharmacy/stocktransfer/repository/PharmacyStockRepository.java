
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.PharmacyStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PharmacyStockRepository
        extends JpaRepository<PharmacyStock, Integer> {

    List<PharmacyStock> findByActiveTrue();

    List<PharmacyStock> findByPharmacyIdAndMedicineIdAndActiveTrueOrderByExpiryDateAsc(
            Integer pharmacyId,
            Integer medicineId
    );

    List<PharmacyStock> findByPharmacyIdAndMedicineIdAndBatchNumberAndActiveTrue(
            Integer pharmacyId,
            Integer medicineId,
            String batchNumber
    );
}
