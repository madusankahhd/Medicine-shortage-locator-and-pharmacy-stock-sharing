
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.PharmacyStock;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PharmacyStockRepository
        extends MongoRepository<PharmacyStock, Integer> {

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
