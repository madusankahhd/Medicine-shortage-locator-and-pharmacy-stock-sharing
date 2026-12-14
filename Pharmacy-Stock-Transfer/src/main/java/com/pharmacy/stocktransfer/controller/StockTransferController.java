
package com.pharmacy.stocktransfer.controller;

import com.pharmacy.stocktransfer.entity.StockTransfer;
import com.pharmacy.stocktransfer.service.StockTransferService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock-transfers")
@CrossOrigin(
        origins = "http://localhost:5173",
        methods = {
                RequestMethod.GET,
                RequestMethod.POST,
                RequestMethod.OPTIONS
        },
        allowedHeaders = "*"
)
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

    // Get all stock transfer records
    @GetMapping
    public ResponseEntity<List<StockTransfer>> getAllTransfers() {

        return ResponseEntity.ok(
                stockTransferService.getAllTransfers()
        );
    }

    // Get a stock transfer by ID
    @GetMapping("/{transferId}")
    public ResponseEntity<StockTransfer> getTransferById(
            @PathVariable Integer transferId) {

        return ResponseEntity.ok(
                stockTransferService.getTransferById(transferId)
        );
    }
}
