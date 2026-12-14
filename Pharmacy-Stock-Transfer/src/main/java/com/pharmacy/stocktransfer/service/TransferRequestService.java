
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.TransferRequest;
import com.pharmacy.stocktransfer.entity.PharmacyStock;
import com.pharmacy.stocktransfer.repository.TransferRequestRepository;
import com.pharmacy.stocktransfer.repository.StockTransferRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TransferRequestService {

    private final TransferRequestRepository transferRequestRepository;
    private final PharmacyStockService pharmacyStockService;
    private final StockTransferRepository stockTransferRepository;
    private final MongoSequenceService sequenceService;

    public TransferRequestService(
            TransferRequestRepository transferRequestRepository,
            PharmacyStockService pharmacyStockService,
            StockTransferRepository stockTransferRepository,
            MongoSequenceService sequenceService) {

        this.transferRequestRepository = transferRequestRepository;
        this.pharmacyStockService = pharmacyStockService;
        this.stockTransferRepository = stockTransferRepository;
        this.sequenceService = sequenceService;
    }

    // Create a new transfer request
    public TransferRequest createRequest(TransferRequest request) {

        request.setRequestId(
                sequenceService.generateSequence("transfer_request")
        );

        if (request.getRequestDate() == null) {
            request.setRequestDate(LocalDateTime.now());
        }

        if (request.getStatus() == null) {
            request.setStatus("PENDING");
        }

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

    // Approve a request and reserve the exact FEFO batch
    public TransferRequest approveRequest(Integer id) {

        TransferRequest request = transferRequestRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Transfer request not found"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending requests can be approved");
        }

        PharmacyStock reservedStock = pharmacyStockService.reserveStock(
                request.getSupplyingPharmacyId(),
                request.getMedicineId(),
                request.getRequestedQuantity()
        );

        request.setReservedStockId(reservedStock.getStockId());
        request.setStatus("APPROVED");

        return transferRequestRepository.save(request);
    }

    // Reject a transfer request
    public TransferRequest rejectRequest(Integer id, String reason) {

        TransferRequest request = transferRequestRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Transfer request not found"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending requests can be rejected");
        }

        request.setStatus("REJECTED");
        request.setRejectionReason(reason);

        return transferRequestRepository.save(request);
    }

    // Cancel an approved request and release its exact reserved batch
    public TransferRequest cancelRequest(Integer id) {

        TransferRequest request = transferRequestRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Transfer request not found"));

        if (!"APPROVED".equals(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only approved requests can be cancelled");
        }

        if (stockTransferRepository.existsByRequestId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Completed transfers cannot be cancelled");
        }

        if (request.getReservedStockId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No reserved stock batch found for this request");
        }

        pharmacyStockService.releaseReservedStock(
                request.getReservedStockId(),
                request.getRequestedQuantity()
        );

        request.setStatus("CANCELLED");

        return transferRequestRepository.save(request);
    }
}
