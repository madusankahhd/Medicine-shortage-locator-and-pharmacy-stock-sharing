package com.pharmacy.stock.controller;

import com.pharmacy.stock.dto.StockRequest;
import com.pharmacy.stock.dto.StockUpdateRequest;
import com.pharmacy.stock.entity.StockAlert;
import com.pharmacy.stock.entity.StockHistory;
import com.pharmacy.stock.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stock")
@CrossOrigin(origins = "*")
public class StockController {

    private final StockService service;

    public StockController(StockService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<StockAlert.Stock> add(@Valid @RequestBody StockRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addStock(req));
    }

    @GetMapping("/pharmacy/{pharmacyId}")
    public List<StockAlert.Stock> byPharmacy(@PathVariable String pharmacyId) { return service.byPharmacy(pharmacyId); }

    @PutMapping("/{id}")
    public StockAlert.Stock update(@PathVariable String id, @Valid @RequestBody StockUpdateRequest req) {
        return service.updateStock(id, req);
    }

    @GetMapping("/low-stock")
    public List<StockAlert.Stock> lowStock(@RequestParam(required = false) String pharmacyId) { return service.lowStock(pharmacyId); }

    @GetMapping("/medicine/{medicineId}")
    public List<StockAlert.Stock> byMedicine(@PathVariable String medicineId) { return service.byMedicine(medicineId); }

    // ---- extras ----
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.deleteStock(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/expiring")
    public List<StockAlert.Stock> expiring(@RequestParam(required = false) Integer days) { return service.expiring(days); }

    @GetMapping("/{id}/history")
    public List<StockHistory> history(@PathVariable String id) { return service.history(id); }

    @GetMapping("/alerts")
    public List<StockAlert> alerts(@RequestParam(required = false) String pharmacyId) { return service.alerts(pharmacyId); }
}
