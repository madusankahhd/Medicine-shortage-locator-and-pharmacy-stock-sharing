
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.TransferStatusHistory;
import com.pharmacy.stocktransfer.repository.TransferStatusHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransferStatusHistoryService {

    private final TransferStatusHistoryRepository repository;

    public TransferStatusHistoryService(
            TransferStatusHistoryRepository repository) {
        this.repository = repository;
    }

    // Record a transfer status change
    public TransferStatusHistory recordStatusChange(
            Integer transferId,
            String previousStatus,
            String newStatus,
            Integer changedBy) {

        TransferStatusHistory history = new TransferStatusHistory();

        history.setTransferId(transferId);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);

        return repository.save(history);
    }

    // Get all status history records
    public List<TransferStatusHistory> getAllHistory() {
        return repository.findAll();
    }

    // Get history for a particular transfer
    public List<TransferStatusHistory> getHistoryByTransferId(
            Integer transferId) {

        return repository.findAll().stream()
                .filter(history ->
                        transferId.equals(history.getTransferId()))
                .toList();
    }
}
