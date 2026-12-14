package com.pharmacy.stock.controller;
import com.pharmacy.stock.dto.Dtos.*;
import com.pharmacy.stock.model.*;
import com.pharmacy.stock.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/stock") @RequiredArgsConstructor
public class StockController {
    private final StockService service;

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Stock add(@Valid @RequestBody StockRequest r) { return service.add(r); }

    @GetMapping("/{id}")
    public Stock get(@PathVariable Long id) { return service.get(id); }

    @GetMapping("/pharmacy/{pharmacyId}")
    public List<Stock> byPharmacy(@PathVariable Long pharmacyId) { return service.byPharmacy(pharmacyId); }

    @GetMapping("/medicine/{medicineId}")
    public List<Stock> byMedicine(@PathVariable Long medicineId, @RequestParam(defaultValue = "false") boolean availableOnly) {
        return service.byMedicine(medicineId, availableOnly);
    }

    @PutMapping("/{id}")
    public Stock update(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest r) { return service.update(id, r); }

    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long id) { service.remove(id); }

    /** Low-stock and out-of-stock entries, optionally for one pharmacy. */
    @GetMapping("/low-stock")
    public List<Stock> lowStock(@RequestParam(required = false) Long pharmacyId) { return service.lowStock(pharmacyId); }

    @GetMapping("/expiring")
    public List<Stock> expiring(@RequestParam(defaultValue = "30") int days) { return service.expiring(days); }

    @GetMapping("/{id}/history")
    public List<StockHistory> history(@PathVariable Long id) { return service.history(id); }

    @GetMapping("/alerts")
    public List<StockAlert> alerts(@RequestParam Long pharmacyId) { return service.alerts(pharmacyId); }

    /** Internal: used by the stock-sharing service when a transfer completes. */
    @PostMapping("/adjust")
    public Stock adjust(@Valid @RequestBody AdjustRequest r) { return service.adjust(r); }
}
