
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.TransferStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferStatusHistoryRepository
        extends JpaRepository<TransferStatusHistory, Integer> {
}
