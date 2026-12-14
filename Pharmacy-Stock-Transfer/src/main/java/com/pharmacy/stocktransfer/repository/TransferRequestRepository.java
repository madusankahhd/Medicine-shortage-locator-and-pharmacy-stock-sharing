
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.TransferRequest;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferRequestRepository
        extends MongoRepository<TransferRequest, Integer> {
}
