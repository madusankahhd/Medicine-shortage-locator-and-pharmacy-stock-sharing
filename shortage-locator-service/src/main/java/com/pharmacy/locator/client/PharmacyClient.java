package com.pharmacy.locator.client;

import com.pharmacy.locator.dto.PharmacyDto;
import com.pharmacy.locator.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

// Talks to Member 1's pharmacy-management service
@Component
public class PharmacyClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PharmacyClient(RestTemplate restTemplate, @Value("${pharmacy.service.url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<PharmacyDto> getAllPharmacies() {
        try {
            PharmacyDto[] pharmacies = restTemplate.getForObject(baseUrl + "/api/pharmacies", PharmacyDto[].class);
            return pharmacies == null ? List.of() : Arrays.asList(pharmacies);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Pharmacy service is not available at " + baseUrl);
        }
    }
}
