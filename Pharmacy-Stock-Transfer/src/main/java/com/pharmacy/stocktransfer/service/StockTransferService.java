
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.StockTransfer;
import com.pharmacy.stocktransfer.repository.StockTransferRepository;
import com.pharmacy.stocktransfer.repository.TransferRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class StockTransferService {

    private final StockTransferRepository stockTransferRepository;
    private final TransferRequestRepository transferRequestRepository;
    private final PharmacyStockService pharmacyStockService;
    private final TransferStatusHistoryService historyService;

    public StockTransferService(
            StockTransferRepository stockTransferRepository,
            TransferRequestRepository transferRequestRepository,
            PharmacyStockService pharmacyStockService,
            TransferStatusHistoryService historyService) {

        this.stockTransferRepository = stockTransferRepository;
        this.transferRequestRepository = transferRequestRepository;
        this.pharmacyStockService = pharmacyStockService;
        this.historyService = historyService;
    }

    // Complete an approved stock transfer
    @Transactional
    public StockTransfer completeTransfer(Integer requestId) {

        // Find the transfer request
        var request = transferRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Transfer request not found"));

        // Check whether the request is approved
        if (!"APPROVED".equals(request.getStatus())) {
            throw new RuntimeException(
                    "Only approved requests can be transferred");
        }

        // Prevent duplicate transfers
        if (stockTransferRepository.findAll().stream()
                .anyMatch(t -> requestId.equals(t.getRequestId()))) {

            throw new RuntimeException(
                    "This transfer has already been processed");
        }

        // Deduct transferred quantity from reserved stock
        var stock = pharmacyStockService.completeReservedTransfer(
                request.getSupplyingPharmacyId(),
                request.getMedicineId(),
                request.getRequestedQuantity()
        );

        // Create transfer record
        StockTransfer transfer = new StockTransfer();

        transfer.setRequestId(requestId);
        transfer.setBatchNumber(stock.getBatchNumber());
        transfer.setTransferQuantity(request.getRequestedQuantity());
        transfer.setStatus("COMPLETED");
        transfer.setDispatchDate(LocalDateTime.now());
        transfer.setReceivedDate(LocalDateTime.now());

        // Save transfer record
        StockTransfer savedTransfer =
                stockTransferRepository.save(transfer);

        // Record status history
        historyService.recordStatusChange(
                savedTransfer.getTransferId(),
                "APPROVED",
                "COMPLETED",
                1
        );

        return savedTransfer;
    }
}
