
package com.pharmacy.stocktransfer.controller;

import com.pharmacy.stocktransfer.entity.TransferStatusHistory;
import com.pharmacy.stocktransfer.service.TransferStatusHistoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfer-history")
public class TransferStatusHistoryController {

    private final TransferStatusHistoryService historyService;

    public TransferStatusHistoryController(
            TransferStatusHistoryService historyService) {
        this.historyService = historyService;
    }

    // Get all transfer history
    @GetMapping
    public List<TransferStatusHistory> getAllHistory() {
        return historyService.getAllHistory();
    }

    // Get history for a specific transfer
    @GetMapping("/{transferId}")
    public List<TransferStatusHistory> getHistoryByTransferId(
            @PathVariable Integer transferId) {

        return historyService.getHistoryByTransferId(transferId);
    }
}
