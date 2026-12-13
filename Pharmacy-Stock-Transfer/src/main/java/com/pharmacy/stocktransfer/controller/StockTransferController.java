
package com.pharmacy.stocktransfer.controller;

import com.pharmacy.stocktransfer.entity.StockTransfer;
import com.pharmacy.stocktransfer.service.StockTransferService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock-transfers")
public class StockTransferController {

    private final StockTransferService stockTransferService;

    public StockTransferController(
            StockTransferService stockTransferService) {
        this.stockTransferService = stockTransferService;
    }

    // Complete an approved transfer
    @PostMapping("/complete/{requestId}")
    public ResponseEntity<StockTransfer> completeTransfer(
            @PathVariable Integer requestId) {

        StockTransfer transfer =
                stockTransferService.completeTransfer(requestId);

        return ResponseEntity.ok(transfer);
    }
}
