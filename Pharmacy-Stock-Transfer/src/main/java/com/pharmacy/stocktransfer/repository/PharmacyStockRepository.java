
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.PharmacyStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PharmacyStockRepository
        extends JpaRepository<PharmacyStock, Integer> {

    Optional<PharmacyStock> findByPharmacyIdAndMedicineId(
            Integer pharmacyId,
            Integer medicineId
    );
}

