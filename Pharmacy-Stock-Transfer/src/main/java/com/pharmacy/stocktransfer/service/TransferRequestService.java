
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.TransferRequest;
import com.pharmacy.stocktransfer.repository.TransferRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TransferRequestService {

    private final TransferRequestRepository transferRequestRepository;

    public TransferRequestService(TransferRequestRepository transferRequestRepository) {
        this.transferRequestRepository = transferRequestRepository;
    }

    // Create a new transfer request
    public TransferRequest createRequest(TransferRequest request) {
        return transferRequestRepository.save(request);
    }

    // Get all transfer requests
    public List<TransferRequest> getAllRequests() {
        return transferRequestRepository.findAll();
    }

    // Get a transfer request by ID
    public Optional<TransferRequest> getRequestById(Integer id) {
        return transferRequestRepository.findById(id);
    }

    // Update a transfer request
    public TransferRequest updateRequest(TransferRequest request) {
        return transferRequestRepository.save(request);
    }

    // Delete a transfer request
    public void deleteRequest(Integer id) {
        transferRequestRepository.deleteById(id);
    }

    // Approve a transfer request
    public TransferRequest approveRequest(Integer id) {

        TransferRequest request = transferRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transfer request not found"));

        request.setStatus("APPROVED");

        return transferRequestRepository.save(request);
    }

    // Reject a transfer request
    public TransferRequest rejectRequest(Integer id, String reason) {

        TransferRequest request = transferRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transfer request not found"));

        request.setStatus("REJECTED");
        request.setRejectionReason(reason);

        return transferRequestRepository.save(request);
    }

}
