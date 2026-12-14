package com.pharmacy.sharing.service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Component @RequiredArgsConstructor @Slf4j
public class RemoteClient {
    private final RestTemplate rest;

    public void requirePharmacy(Long id) {
        try {
            rest.getForObject("http://user-pharmacy-service/api/pharmacies/{id}", Map.class, id);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown pharmacy " + id);
        }
    }

    /** Moves stock in the stock service (negative delta removes stock). */
    public void adjustStock(Long pharmacyId, Long medicineId, int delta, String reason) {
        try {
            rest.postForObject("http://pharmacy-stock-service/api/stock/adjust",
                Map.of("pharmacyId", pharmacyId, "medicineId", medicineId, "delta", delta, "reason", reason), Void.class);
        } catch (HttpStatusCodeException e) {
            throw new ResponseStatusException(e.getStatusCode(), "Stock service: " + e.getResponseBodyAsString());
        }
    }

    public void notifyPharmacy(Long pharmacyId, String type, String title, String message) {
        try {
            rest.postForObject("http://notification-service/api/notifications",
                Map.of("recipientType", "PHARMACY", "recipientId", pharmacyId, "type", type, "title", title, "message", message), Void.class);
        } catch (Exception e) { log.warn("Notification not sent: {}", e.getMessage()); }
    }
}
