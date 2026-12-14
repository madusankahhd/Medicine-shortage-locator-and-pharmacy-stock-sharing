package com.pharmacy.stock.service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

/** Calls to other microservices (resolved by name through Eureka). */
@Component @RequiredArgsConstructor @Slf4j
public class RemoteServices {
    private final RestTemplate rest;

    public Map<String, Object> medicine(Long id) { return get("http://medicine-catalogue-service/api/medicines/" + id, "medicine " + id); }
    public Map<String, Object> pharmacy(Long id) { return get("http://user-pharmacy-service/api/pharmacies/" + id, "pharmacy " + id); }

    @SuppressWarnings("unchecked")
    private Map<String, Object> get(String url, String what) {
        try {
            return rest.getForObject(url, Map.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown " + what);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Could not verify " + what + ": dependent service unavailable");
        }
    }

    public void notifyPharmacy(Long pharmacyId, String type, String title, String message) {
        try {
            rest.postForObject("http://notification-service/api/notifications",
                Map.of("recipientType", "PHARMACY", "recipientId", pharmacyId, "type", type, "title", title, "message", message), Void.class);
        } catch (Exception e) { log.warn("Notification not sent: {}", e.getMessage()); }
    }

    /** Tells the locator that a medicine is available again so waiting users can be notified. */
    public void locatorRestocked(Long medicineId) {
        try {
            rest.postForObject("http://shortage-locator-service/api/locator/internal/restocked?medicineId={id}", null, Void.class, medicineId);
        } catch (Exception e) { log.warn("Locator not informed: {}", e.getMessage()); }
    }
}
