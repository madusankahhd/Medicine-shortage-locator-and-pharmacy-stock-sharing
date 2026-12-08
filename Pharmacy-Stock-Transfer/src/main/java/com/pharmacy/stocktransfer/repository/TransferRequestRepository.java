
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.TransferRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferRequestRepository
        extends JpaRepository<TransferRequest, Integer> {
}

