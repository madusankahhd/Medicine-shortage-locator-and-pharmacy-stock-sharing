
package com.pharmacy.stocktransfer.service;

import com.pharmacy.stocktransfer.entity.StockTransfer;
import com.pharmacy.stocktransfer.entity.PharmacyStock;
import com.pharmacy.stocktransfer.entity.TransferRequest;

import com.pharmacy.stocktransfer.repository.StockTransferRepository;
import com.pharmacy.stocktransfer.repository.TransferRequestRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockTransferService {

    private final StockTransferRepository stockTransferRepository;
    private final TransferRequestRepository transferRequestRepository;
    private final PharmacyStockService pharmacyStockService;
    private final TransferStatusHistoryService historyService;
    private final StockTransactionService transactionService;
    private final MongoSequenceService sequenceService;

    public StockTransferService(
            StockTransferRepository stockTransferRepository,
            TransferRequestRepository transferRequestRepository,
            PharmacyStockService pharmacyStockService,
            TransferStatusHistoryService historyService,
            StockTransactionService transactionService,
            MongoSequenceService sequenceService) {

        this.stockTransferRepository = stockTransferRepository;
        this.transferRequestRepository = transferRequestRepository;
        this.pharmacyStockService = pharmacyStockService;
        this.historyService = historyService;
        this.transactionService = transactionService;
        this.sequenceService = sequenceService;
    }

    // Complete a transfer between two pharmacies
    public StockTransfer completeTransfer(Integer requestId) {

        TransferRequest request = transferRequestRepository.findById(requestId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Transfer request not found"));

        if (!"APPROVED".equals(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only approved requests can be transferred");
        }

        if (stockTransferRepository.existsByRequestId(requestId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This transfer has already been processed");
        }

        if (request.getReservedStockId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No reserved stock batch found");
        }

        PharmacyStock supplyingStock =
                pharmacyStockService.getStockByIdOrThrow(
                        request.getReservedStockId());

        if (!supplyingStock.getPharmacyId()
                .equals(request.getSupplyingPharmacyId())
                || !supplyingStock.getMedicineId()
                .equals(request.getMedicineId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Reserved stock batch does not match the request");
        }

        // Deduct reserved stock from supplying pharmacy
        PharmacyStock deductedStock =
                pharmacyStockService.completeReservedTransfer(
                        request.getReservedStockId(),
                        request.getRequestedQuantity());

        // Create transfer record
        StockTransfer transfer = new StockTransfer();

        transfer.setTransferId(
                sequenceService.generateSequence("stock_transfer"));

        transfer.setRequestId(requestId);
        transfer.setBatchNumber(deductedStock.getBatchNumber());
        transfer.setTransferQuantity(request.getRequestedQuantity());
        transfer.setStatus("COMPLETED");
        transfer.setDispatchDate(LocalDateTime.now());
        transfer.setReceivedDate(LocalDateTime.now());

        StockTransfer savedTransfer =
                stockTransferRepository.save(transfer);

        // Record ONE OUT transaction for supplying pharmacy
        transactionService.recordTransaction(
                request.getSupplyingPharmacyId(),
                request.getMedicineId(),
                savedTransfer.getTransferId(),
                deductedStock.getStockId(),
                "OUT",
                request.getRequestedQuantity()
        );

        // Create receiving pharmacy stock
        PharmacyStock receivedStock = new PharmacyStock();

        receivedStock.setPharmacyId(request.getRequestingPharmacyId());
        receivedStock.setMedicineId(request.getMedicineId());
        receivedStock.setBatchNumber(deductedStock.getBatchNumber());
        receivedStock.setTotalQuantity(request.getRequestedQuantity());
        receivedStock.setReservedQuantity(0);
        receivedStock.setExpiryDate(deductedStock.getExpiryDate());
        receivedStock.setAvailableForSharing(true);

        // Save receiving stock and record ONE IN transaction
        pharmacyStockService.addReceivedStock(
                receivedStock,
                savedTransfer.getTransferId());

        // Record transfer status history
        historyService.recordStatusChange(
                savedTransfer.getTransferId(),
                "APPROVED",
                "COMPLETED",
                1);

        // Update request status
        request.setStatus("COMPLETED");
        transferRequestRepository.save(request);

        return savedTransfer;
    }

    // Get all transfers
    public List<StockTransfer> getAllTransfers() {
        return stockTransferRepository.findAll();
    }

    // Get transfer by ID
    public StockTransfer getTransferById(Integer transferId) {

        return stockTransferRepository.findById(transferId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Stock transfer not found"));
    }
}
