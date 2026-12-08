package com.pharmacy.stock.service;

import com.pharmacy.stock.dto.StockRequest;
import com.pharmacy.stock.dto.StockUpdateRequest;
import com.pharmacy.stock.entity.*;
import com.pharmacy.stock.exception.ConflictException;
import com.pharmacy.stock.exception.NotFoundException;
import com.pharmacy.stock.repository.StockAlertRepository;
import com.pharmacy.stock.repository.StockHistoryRepository;
import com.pharmacy.stock.repository.StockRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class StockService {

    private final StockRepository stockRepo;
    private final StockHistoryRepository historyRepo;
    private final StockAlertRepository alertRepo;
    private final int expiryWarningDays;
    private final int defaultThreshold;

    public StockService(StockRepository stockRepo, StockHistoryRepository historyRepo,
                        StockAlertRepository alertRepo,
                        @Value("${stock.expiry-warning-days:30}") int expiryWarningDays,
                        @Value("${stock.default-low-threshold:10}") int defaultThreshold) {
        this.stockRepo = stockRepo;
        this.historyRepo = historyRepo;
        this.alertRepo = alertRepo;
        this.expiryWarningDays = expiryWarningDays;
        this.defaultThreshold = defaultThreshold;
    }

    // ---- Add ----
    public StockAlert.Stock addStock(StockRequest r) {
        if (stockRepo.existsByPharmacyIdAndMedicineIdAndBatchNumber(r.getPharmacyId(), r.getMedicineId(), r.getBatchNumber())) {
            throw new ConflictException("This batch already exists for the pharmacy. Use PUT /api/stock/{id} to change its quantity.");
        }
        StockAlert.Stock s = new StockAlert.Stock();
        s.setPharmacyId(r.getPharmacyId());
        s.setMedicineId(r.getMedicineId());
        s.setMedicineName(r.getMedicineName());
        s.setBatchNumber(r.getBatchNumber());
        s.setQuantity(r.getQuantity());
        s.setLowStockThreshold(r.getLowStockThreshold() != null ? r.getLowStockThreshold() : defaultThreshold);
        s.setExpiryDate(r.getExpiryDate());
        s.setCreatedAt(Instant.now());
        s.setLastUpdated(s.getCreatedAt());
        s.setStatus(computeStatus(s));
        s = stockRepo.save(s);
        record(s, StockHistory.Action.ADDED, null, s.getQuantity());
        refreshAlerts(s);
        return s;
    }

    // ---- Update ----
    public StockAlert.Stock updateStock(String id, StockUpdateRequest r) {
        StockAlert.Stock s = get(id);
        int old = s.getQuantity();
        if (r.getQuantity() != null) s.setQuantity(r.getQuantity());
        if (r.getLowStockThreshold() != null) s.setLowStockThreshold(r.getLowStockThreshold());
        if (r.getExpiryDate() != null) s.setExpiryDate(r.getExpiryDate());
        s.setLastUpdated(Instant.now());
        s.setStatus(computeStatus(s));
        s = stockRepo.save(s);
        record(s, StockHistory.Action.UPDATED, old, s.getQuantity());
        refreshAlerts(s);
        return s;
    }

    // ---- Remove ----
    public void deleteStock(String id) {
        StockAlert.Stock s = get(id);
        record(s, StockHistory.Action.REMOVED, s.getQuantity(), null);
        alertRepo.findByStockIdAndResolvedFalse(id).forEach(a -> { a.setResolved(true); alertRepo.save(a); });
        stockRepo.deleteById(id);
    }

    // ---- Queries ----
    public StockAlert.Stock get(String id) {
        return stockRepo.findById(id).orElseThrow(() -> new NotFoundException("Stock entry not found: " + id));
    }

    public List<StockAlert.Stock> byPharmacy(String pharmacyId) { return stockRepo.findByPharmacyId(pharmacyId); }

    public List<StockAlert.Stock> byMedicine(String medicineId) { return stockRepo.findByMedicineId(medicineId); }

    public List<StockAlert.Stock> lowStock(String pharmacyId) {
        var statuses = List.of(StockStatus.LOW_STOCK, StockStatus.OUT_OF_STOCK);
        return pharmacyId == null ? stockRepo.findByStatusIn(statuses)
                                  : stockRepo.findByPharmacyIdAndStatusIn(pharmacyId, statuses);
    }

    public List<StockAlert.Stock> expiring(Integer days) {
        int d = days != null ? days : expiryWarningDays;
        return stockRepo.findByExpiryDateBetween(LocalDate.now().minusYears(50), LocalDate.now().plusDays(d));
    }

    public List<StockHistory> history(String stockId) { return historyRepo.findByStockIdOrderByTimestampDesc(stockId); }

    public List<StockAlert> alerts(String pharmacyId) {
        return pharmacyId == null ? alertRepo.findByResolvedFalseOrderByCreatedAtDesc()
                                  : alertRepo.findByPharmacyIdAndResolvedFalse(pharmacyId);
    }

    // ---- Helpers ----
    StockStatus computeStatus(StockAlert.Stock s) {
        if (s.getQuantity() <= 0) return StockStatus.OUT_OF_STOCK;
        if (s.getQuantity() <= s.getLowStockThreshold()) return StockStatus.LOW_STOCK;
        return StockStatus.IN_STOCK;
    }

    private void record(StockAlert.Stock s, StockHistory.Action action, Integer oldQ, Integer newQ) {
        StockHistory h = new StockHistory();
        h.setStockId(s.getId());
        h.setPharmacyId(s.getPharmacyId());
        h.setMedicineId(s.getMedicineId());
        h.setAction(action);
        h.setOldQuantity(oldQ);
        h.setNewQuantity(newQ);
        h.setTimestamp(Instant.now());
        historyRepo.save(h);
    }

    /** Resolve old alerts for this stock row, then raise whatever is true now. */
    void refreshAlerts(StockAlert.Stock s) {
        alertRepo.findByStockIdAndResolvedFalse(s.getId()).forEach(a -> { a.setResolved(true); alertRepo.save(a); });
        String name = s.getMedicineName() != null ? s.getMedicineName() : s.getMedicineId();
        if (s.getStatus() == StockStatus.OUT_OF_STOCK) {
            raise(s, StockAlert.Type.OUT_OF_STOCK, name + " is out of stock");
        } else if (s.getStatus() == StockStatus.LOW_STOCK) {
            raise(s, StockAlert.Type.LOW_STOCK, name + " is low (" + s.getQuantity() + " left, threshold " + s.getLowStockThreshold() + ")");
        }
        LocalDate today = LocalDate.now();
        if (s.getExpiryDate().isBefore(today)) {
            raise(s, StockAlert.Type.EXPIRED, name + " batch " + s.getBatchNumber() + " expired on " + s.getExpiryDate());
        } else if (!s.getExpiryDate().isAfter(today.plusDays(expiryWarningDays))) {
            raise(s, StockAlert.Type.EXPIRING_SOON, name + " batch " + s.getBatchNumber() + " expires on " + s.getExpiryDate());
        }
    }

    private void raise(StockAlert.Stock s, StockAlert.Type type, String message) {
        StockAlert a = new StockAlert();
        a.setStockId(s.getId());
        a.setPharmacyId(s.getPharmacyId());
        a.setMedicineId(s.getMedicineId());
        a.setType(type);
        a.setMessage(message);
        a.setCreatedAt(Instant.now());
        alertRepo.save(a);
    }
}
