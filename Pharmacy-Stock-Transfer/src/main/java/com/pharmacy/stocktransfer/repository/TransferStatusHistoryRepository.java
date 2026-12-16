
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.TransferStatusHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransferStatusHistoryRepository
        extends MongoRepository<TransferStatusHistory, Integer> {

    List<TransferStatusHistory> findByTransferId(Integer transferId);

}
