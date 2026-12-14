package com.pharmacy.locator.service;
import com.pharmacy.locator.dto.Dtos.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component @RequiredArgsConstructor @Slf4j
public class RemoteClient {
    private final RestTemplate rest;

    public List<MedicineDto> searchMedicines(String name) {
        return list(rest.getForObject("http://medicine-catalogue-service/api/medicines/search?name={n}", MedicineDto[].class, name));
    }
    public MedicineDto medicine(Long id) {
        try {
            return rest.getForObject("http://medicine-catalogue-service/api/medicines/{id}", MedicineDto.class, id);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found");
        }
    }
    public List<StockDto> stockForMedicine(Long medicineId) {
        return list(rest.getForObject("http://pharmacy-stock-service/api/stock/medicine/{id}", StockDto[].class, medicineId));
    }
    public List<StockDto> lowStock() {
        return list(rest.getForObject("http://pharmacy-stock-service/api/stock/low-stock", StockDto[].class));
    }
    /** Only verified pharmacies are shown to the public. */
    public List<PharmacyDto> pharmacies() {
        return list(rest.getForObject("http://user-pharmacy-service/api/pharmacies?status=VERIFIED", PharmacyDto[].class));
    }
    public void notifyUser(Long userId, String title, String message) {
        try {
            rest.postForObject("http://notification-service/api/notifications",
                Map.of("recipientType", "USER", "recipientId", userId, "type", "MEDICINE_AVAILABLE", "title", title, "message", message), Void.class);
        } catch (Exception e) { log.warn("Notification not sent: {}", e.getMessage()); }
    }
    private static <T> List<T> list(T[] a) { return a == null ? List.of() : Arrays.asList(a); }
}
