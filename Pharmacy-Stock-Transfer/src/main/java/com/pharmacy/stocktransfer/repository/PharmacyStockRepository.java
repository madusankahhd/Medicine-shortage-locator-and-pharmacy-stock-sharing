
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.PharmacyStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PharmacyStockRepository
        extends JpaRepository<PharmacyStock, Integer> {

}

