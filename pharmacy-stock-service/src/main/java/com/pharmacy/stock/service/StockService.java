package com.pharmacy.stock.service;
import com.pharmacy.stock.dto.Dtos.*;
import com.pharmacy.stock.model.*;
import com.pharmacy.stock.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service @RequiredArgsConstructor
public class StockService {
    private final StockRepository stocks;
    private final StockHistoryRepository history;
    private final StockAlertRepository alerts;
    private final RemoteServices remote;

    @Transactional
    public Stock add(StockRequest r) {
        remote.pharmacy(r.pharmacyId());
        Map<String, Object> med = remote.medicine(r.medicineId());
        if (stocks.findByPharmacyIdAndMedicineId(r.pharmacyId(), r.medicineId()).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock entry already exists for this pharmacy and medicine. Use PUT to update it.");
        Stock s = new Stock();
        s.setPharmacyId(r.pharmacyId());
        s.setMedicineId(r.medicineId());
        s.setMedicineName(String.valueOf(med.get("name")));
        s.setQuantity(r.quantity());
        if (r.lowStockThreshold() != null) s.setLowStockThreshold(r.lowStockThreshold());
        s.setExpiryDate(r.expiryDate());
        s.setLastUpdated(LocalDateTime.now());
        stocks.save(s);
        log(s, 0, "ADDED");
        evaluate(s, 0);
        return s;
    }

    @Transactional
    public Stock update(Long id, StockUpdateRequest r) {
        Stock s = get(id);
        int old = s.getQuantity();
        if (r.quantity() != null) s.setQuantity(r.quantity());
        if (r.lowStockThreshold() != null) s.setLowStockThreshold(r.lowStockThreshold());
        if (r.expiryDate() != null) s.setExpiryDate(r.expiryDate());
        s.setLastUpdated(LocalDateTime.now());
        stocks.save(s);
        log(s, old, "UPDATED");
        evaluate(s, old);
        return s;
    }

    @Transactional
    public void remove(Long id) {
        Stock s = get(id);
        log(s, s.getQuantity(), "REMOVED");
        stocks.delete(s);
    }

    /** Used for transfers between pharmacies. Creates the stock row if a pharmacy receives a medicine it did not stock. */
    @Transactional
    public Stock adjust(AdjustRequest r) {
        Stock s = stocks.findByPharmacyIdAndMedicineId(r.pharmacyId(), r.medicineId()).orElse(null);
        if (s == null) {
            if (r.delta() <= 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Pharmacy has no stock of this medicine");
            Map<String, Object> med = remote.medicine(r.medicineId());
            s = new Stock();
            s.setPharmacyId(r.pharmacyId());
            s.setMedicineId(r.medicineId());
            s.setMedicineName(String.valueOf(med.get("name")));
            s.setQuantity(0);
            stocks.save(s);
        }
        int old = s.getQuantity();
        int updated = old + r.delta();
        if (updated < 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock: only " + old + " available");
        s.setQuantity(updated);
        s.setLastUpdated(LocalDateTime.now());
        stocks.save(s);
        log(s, old, r.reason() == null ? "ADJUSTED" : r.reason());
        evaluate(s, old);
        return s;
    }

    public Stock get(Long id) {
        return stocks.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stock entry not found"));
    }
    public List<Stock> byPharmacy(Long pharmacyId) { return stocks.findByPharmacyId(pharmacyId); }
    public List<Stock> byMedicine(Long medicineId, boolean availableOnly) {
        return availableOnly ? stocks.findByMedicineIdAndQuantityGreaterThan(medicineId, 0) : stocks.findByMedicineId(medicineId);
    }
    public List<Stock> lowStock(Long pharmacyId) {
        return pharmacyId == null ? stocks.findAllLowStock() : stocks.findLowStockByPharmacy(pharmacyId);
    }
    public List<Stock> expiring(int days) {
        return stocks.findByExpiryDateLessThanEqualAndQuantityGreaterThan(LocalDate.now().plusDays(days), 0);
    }
    public List<StockHistory> history(Long stockId) { return history.findByStockIdOrderByChangedAtDesc(stockId); }
    public List<StockAlert> alerts(Long pharmacyId) { return alerts.findByPharmacyIdOrderByCreatedAtDesc(pharmacyId); }

    /** Daily job: raise an alert for stock that expires within 30 days. */
    @Transactional
    public void scanExpiring() {
        for (Stock s : expiring(30))
            if (!alerts.existsByStockIdAndTypeAndResolvedFalse(s.getId(), AlertType.EXPIRING_STOCK))
                raise(s, AlertType.EXPIRING_STOCK, s.getMedicineName() + " expires on " + s.getExpiryDate());
    }

    private void log(Stock s, int oldQty, String action) {
        history.save(new StockHistory(null, s.getId(), s.getPharmacyId(), s.getMedicineId(), oldQty, s.getQuantity(), action, LocalDateTime.now()));
    }

    private void evaluate(Stock s, int oldQty) {
        int q = s.getQuantity(), t = s.getLowStockThreshold();
        if (q <= 0 && oldQty > 0) raise(s, AlertType.OUT_OF_STOCK, s.getMedicineName() + " is out of stock");
        else if (q > 0 && q <= t && (oldQty > t || oldQty <= 0)) raise(s, AlertType.LOW_STOCK, s.getMedicineName() + " is running low (" + q + " left)");
        if (q > 0 && oldQty <= 0) remote.locatorRestocked(s.getMedicineId());
    }

    private void raise(Stock s, AlertType type, String message) {
        alerts.save(new StockAlert(null, s.getId(), s.getPharmacyId(), s.getMedicineId(), type, message, false, LocalDateTime.now()));
        remote.notifyPharmacy(s.getPharmacyId(), type.name(), type.name().replace('_', ' '), message);
    }
}
