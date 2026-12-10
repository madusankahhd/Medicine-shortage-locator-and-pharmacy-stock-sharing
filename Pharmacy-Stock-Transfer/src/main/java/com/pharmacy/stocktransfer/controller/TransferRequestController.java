
package com.pharmacy.stocktransfer.controller;

import com.pharmacy.stocktransfer.entity.TransferRequest;
import com.pharmacy.stocktransfer.service.TransferRequestService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfer-requests")
@CrossOrigin
public class TransferRequestController {

    private final TransferRequestService transferRequestService;

    public TransferRequestController(TransferRequestService transferRequestService) {
        this.transferRequestService = transferRequestService;
    }

    // Create a new transfer request
    @PostMapping
    public TransferRequest createRequest(
            @Valid @RequestBody TransferRequest request) {

        return transferRequestService.createRequest(request);
    }

    // Get all transfer requests
    @GetMapping
    public List<TransferRequest> getAllRequests() {
        return transferRequestService.getAllRequests();
    }

    // Get a request by ID
    @GetMapping("/{id}")
    public ResponseEntity<TransferRequest> getRequestById(
            @PathVariable Integer id) {

        return transferRequestService.getRequestById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Update a request
    @PutMapping("/{id}")
    public ResponseEntity<TransferRequest> updateRequest(
            @PathVariable Integer id,
            @Valid @RequestBody TransferRequest request) {

        if (!transferRequestService.getRequestById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        request.setRequestId(id);

        return ResponseEntity.ok(
                transferRequestService.updateRequest(request));
    }

    // Delete a request
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRequest(@PathVariable Integer id) {

        if (!transferRequestService.getRequestById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        transferRequestService.deleteRequest(id);

        return ResponseEntity.noContent().build();
    }

    // Approve a transfer request
    @PutMapping("/{id}/approve")
    public ResponseEntity<TransferRequest> approveRequest(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                transferRequestService.approveRequest(id));
    }

    // Reject a transfer request
    @PutMapping("/{id}/reject")
    public ResponseEntity<TransferRequest> rejectRequest(
            @PathVariable Integer id,
            @RequestParam String reason) {

        return ResponseEntity.ok(
                transferRequestService.rejectRequest(id, reason));
    }

    // Cancel an approved transfer request
    @PutMapping("/{id}/cancel")
    public ResponseEntity<TransferRequest> cancelRequest(
            @PathVariable Integer id) {

        return ResponseEntity.ok(
                transferRequestService.cancelRequest(id));
    }
}
