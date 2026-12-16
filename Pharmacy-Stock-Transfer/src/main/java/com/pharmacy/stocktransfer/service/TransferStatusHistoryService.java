
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.TransferStatusHistory;
import com.pharmacy.stocktransfer.repository.TransferStatusHistoryRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransferStatusHistoryService {

    private final TransferStatusHistoryRepository repository;
    private final MongoSequenceService sequenceService;

    public TransferStatusHistoryService(
            TransferStatusHistoryRepository repository,
            MongoSequenceService sequenceService) {

        this.repository = repository;
        this.sequenceService = sequenceService;
    }

    public TransferStatusHistory recordStatusChange(
            Integer transferId,
            String previousStatus,
            String newStatus,
            Integer changedBy) {

        TransferStatusHistory history = new TransferStatusHistory();

        history.setHistoryId(
                sequenceService.generateSequence("transfer_status_history")
        );

        history.setTransferId(transferId);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        history.setChangedAt(LocalDateTime.now());

        return repository.save(history);
    }

    public List<TransferStatusHistory> getAllHistory() {
        return repository.findAll();
    }

    public List<TransferStatusHistory> getHistoryByTransferId(
            Integer transferId) {

        return repository.findByTransferId(transferId);
    }
}
