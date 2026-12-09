package com.pharmacy.locator.service;

import com.pharmacy.locator.client.PharmacyClient;
import com.pharmacy.locator.client.StockClient;
import com.pharmacy.locator.dto.AddressDto;
import com.pharmacy.locator.dto.MedicineAvailability;
import com.pharmacy.locator.dto.PharmacyDto;
import com.pharmacy.locator.dto.SearchRequest;
import com.pharmacy.locator.dto.StockDto;
import com.pharmacy.locator.entity.AvailabilityStatus;
import com.pharmacy.locator.entity.SearchHistory;
import com.pharmacy.locator.repository.LocationSearchRepository;
import com.pharmacy.locator.repository.SearchHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LocatorServiceTest {

    PharmacyClient pharmacyClient = mock(PharmacyClient.class);
    StockClient stockClient = mock(StockClient.class);
    SearchHistoryRepository searchHistoryRepository = mock(SearchHistoryRepository.class);
    LocationSearchRepository locationSearchRepository = mock(LocationSearchRepository.class);

    LocatorService service = new LocatorService(pharmacyClient, stockClient, searchHistoryRepository, locationSearchRepository);

    PharmacyDto colomboPharmacy = new PharmacyDto("p1", "City Pharmacy", "0771111111", "city@mail.com", "VERIFIED",
            new AddressDto("Main Street", "Colombo", "Colombo", "00100"));
    PharmacyDto kandyPharmacy = new PharmacyDto("p2", "Kandy Pharmacy", "0772222222", "kandy@mail.com", "VERIFIED",
            new AddressDto("Hill Street", "Kandy", "Kandy", "20000"));

    StockDto stock(String pharmacyId, String medicineId, String name, int quantity, LocalDate expiry) {
        return new StockDto("s1", pharmacyId, medicineId, name, quantity, 10, expiry, Instant.now());
    }

    @BeforeEach
    void setUp() {
        LocalDate nextYear = LocalDate.now().plusYears(1);
        when(pharmacyClient.getAllPharmacies()).thenReturn(List.of(colomboPharmacy, kandyPharmacy));
        when(stockClient.getStockByPharmacy("p1")).thenReturn(List.of(stock("p1", "m1", "Panadol 500mg", 50, nextYear)));
        when(stockClient.getStockByPharmacy("p2")).thenReturn(List.of(stock("p2", "m1", "Panadol 500mg", 5, nextYear)));
    }

    @Test
    void searchFindsMedicineInBothPharmacies() {
        SearchRequest request = new SearchRequest();
        request.setMedicineName("panadol");

        List<MedicineAvailability> results = service.searchByName(request);

        assertEquals(2, results.size());
        assertEquals("City Pharmacy", results.get(0).pharmacyName());   // in stock comes first
        assertEquals(AvailabilityStatus.LOW_STOCK, results.get(1).status());
        verify(searchHistoryRepository).save(any(SearchHistory.class));
    }

    @Test
    void searchCanFilterByCity() {
        SearchRequest request = new SearchRequest();
        request.setMedicineName("panadol");
        request.setCity("kandy");

        List<MedicineAvailability> results = service.searchByName(request);

        assertEquals(1, results.size());
        assertEquals("Kandy Pharmacy", results.get(0).pharmacyName());
    }

    @Test
    void expiredBatchIsNotCounted() {
        List<StockDto> batches = List.of(
                stock("p1", "m1", "Panadol", 100, LocalDate.now().minusDays(1)),
                stock("p1", "m1", "Panadol", 20, LocalDate.now().plusMonths(6)));

        MedicineAvailability result = service.toAvailability(colomboPharmacy, batches);

        assertEquals(20, result.availableQuantity());
    }

    @Test
    void statusIsWorkedOutFromQuantity() {
        assertEquals(AvailabilityStatus.OUT_OF_STOCK, service.getStatus(0, 10));
        assertEquals(AvailabilityStatus.LOW_STOCK, service.getStatus(10, 10));
        assertEquals(AvailabilityStatus.IN_STOCK, service.getStatus(11, 10));
    }

    @Test
    void nearbyNeedsCityOrDistrict() {
        assertThrows(IllegalArgumentException.class, () -> service.findNearby(null, " ", null));
    }
}
