
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.StockTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockTransferRepository
        extends JpaRepository<StockTransfer, Integer> {
    // Check whether a transfer already exists for a request
    boolean existsByRequestId(Integer requestId);
}

