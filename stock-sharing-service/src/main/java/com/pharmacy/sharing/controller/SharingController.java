package com.pharmacy.sharing.controller;
import com.pharmacy.sharing.dto.Dtos.*;
import com.pharmacy.sharing.model.*;
import com.pharmacy.sharing.service.SharingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/sharing") @RequiredArgsConstructor
public class SharingController {
    private final SharingService service;

    @PostMapping("/request") @ResponseStatus(HttpStatus.CREATED)
    public StockRequest create(@Valid @RequestBody CreateRequest r) { return service.create(r); }

    /** direction = INCOMING (asked of this pharmacy) or OUTGOING (sent by this pharmacy); omit for both. */
    @GetMapping("/requests")
    public List<StockRequest> requests(@RequestParam(required = false) Long pharmacyId,
                                       @RequestParam(required = false) RequestStatus status,
                                       @RequestParam(required = false) String direction) {
        return service.list(pharmacyId, status, direction);
    }

    @PutMapping("/request/{id}/accept")
    public StockRequest accept(@PathVariable Long id, @RequestBody(required = false) ActionRequest body) {
        return service.respond(id, true, body == null ? null : body.note());
    }

    @PutMapping("/request/{id}/reject")
    public StockRequest reject(@PathVariable Long id, @RequestBody(required = false) ActionRequest body) {
        return service.respond(id, false, body == null ? null : body.note());
    }

    @GetMapping("/transfers")
    public List<StockTransfer> transfers(@RequestParam(required = false) Long pharmacyId,
                                         @RequestParam(required = false) TransferStatus status) {
        return service.transfers(pharmacyId, status);
    }

    /** Completes an accepted transfer and moves the stock between the two pharmacies. */
    @PutMapping("/transfers/{id}/complete")
    public StockTransfer complete(@PathVariable Long id) { return service.complete(id); }

    @GetMapping("/history")
    public List<TransferHistory> history(@RequestParam(required = false) Long requestId) { return service.history(requestId); }
}
