package com.pharmacy.stock;

import com.pharmacy.stock.dto.StockRequest;
import com.pharmacy.stock.dto.StockUpdateRequest;
import com.pharmacy.stock.entity.*;
import com.pharmacy.stock.exception.ConflictException;
import com.pharmacy.stock.repository.*;
import com.pharmacy.stock.service.StockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StockServiceTest {
    StockRepository stockRepo = mock(StockRepository.class);
    StockHistoryRepository historyRepo = mock(StockHistoryRepository.class);
    StockAlertRepository alertRepo = mock(StockAlertRepository.class);
    StockService service = new StockService(stockRepo, historyRepo, alertRepo, 30, 10);

    @BeforeEach
    void setUp() {
        when(stockRepo.save(any(StockAlert.Stock.class))).thenAnswer(i -> { StockAlert.Stock s = i.getArgument(0); if (s.getId() == null) s.setId("s1"); return s; });
    }

    StockRequest req(int qty, LocalDate exp) {
        StockRequest r = new StockRequest();
        r.setPharmacyId("p1"); r.setMedicineId("m1"); r.setBatchNumber("B1");
        r.setQuantity(qty); r.setExpiryDate(exp);
        return r;
    }

    @Test void inStockWhenAboveThreshold() {
        assertEquals(StockStatus.IN_STOCK, service.addStock(req(50, LocalDate.now().plusYears(1))).getStatus());
    }

    @Test void lowStockAtThreshold() {
        assertEquals(StockStatus.LOW_STOCK, service.addStock(req(10, LocalDate.now().plusYears(1))).getStatus());
    }

    @Test void outOfStockAtZeroRaisesAlert() {
        assertEquals(StockStatus.OUT_OF_STOCK, service.addStock(req(0, LocalDate.now().plusYears(1))).getStatus());
        ArgumentCaptor<StockAlert> c = ArgumentCaptor.forClass(StockAlert.class);
        verify(alertRepo).save(c.capture());
        assertEquals(StockAlert.Type.OUT_OF_STOCK, c.getValue().getType());
    }

    @Test void expiringSoonRaisesAlert() {
        service.addStock(req(50, LocalDate.now().plusDays(10)));
        ArgumentCaptor<StockAlert> c = ArgumentCaptor.forClass(StockAlert.class);
        verify(alertRepo).save(c.capture());
        assertEquals(StockAlert.Type.EXPIRING_SOON, c.getValue().getType());
    }

    @Test void duplicateBatchRejected() {
        when(stockRepo.existsByPharmacyIdAndMedicineIdAndBatchNumber("p1", "m1", "B1")).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.addStock(req(5, LocalDate.now().plusYears(1))));
    }

    @Test void updateChangesStatusTimestampAndWritesHistory() {
        StockAlert.Stock s = service.addStock(req(50, LocalDate.now().plusYears(1)));
        var before = s.getLastUpdated();
        when(stockRepo.findById("s1")).thenReturn(Optional.of(s));
        StockUpdateRequest u = new StockUpdateRequest(); u.setQuantity(3);
        StockAlert.Stock out = service.updateStock("s1", u);
        assertEquals(StockStatus.LOW_STOCK, out.getStatus());
        assertFalse(out.getLastUpdated().isBefore(before));
        verify(historyRepo, times(2)).save(any(StockHistory.class)); // ADDED + UPDATED
    }
}
