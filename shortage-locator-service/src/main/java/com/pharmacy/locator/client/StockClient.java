package com.pharmacy.locator.client;

import com.pharmacy.locator.dto.StockDto;
import com.pharmacy.locator.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

// Talks to Member 3's pharmacy-stock-service
@Component
public class StockClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public StockClient(RestTemplate restTemplate, @Value("${stock.service.url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<StockDto> getStockByPharmacy(String pharmacyId) {
        return get("/api/stock/pharmacy/" + pharmacyId);
    }

    public List<StockDto> getStockByMedicine(String medicineId) {
        return get("/api/stock/medicine/" + medicineId);
    }

    public List<StockDto> getLowStock() {
        return get("/api/stock/low-stock");
    }

    private List<StockDto> get(String path) {
        try {
            StockDto[] stock = restTemplate.getForObject(baseUrl + path, StockDto[].class);
            return stock == null ? List.of() : Arrays.asList(stock);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Stock service is not available at " + baseUrl);
        }
    }
}
