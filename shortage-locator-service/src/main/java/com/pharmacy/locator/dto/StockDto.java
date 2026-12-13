package com.pharmacy.locator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.time.LocalDate;

// One stock batch we get from the stock service (GET /api/stock/...)
@JsonIgnoreProperties(ignoreUnknown = true)
public record StockDto(
        String id,
        String pharmacyId,
        String medicineId,
        String medicineName,
        int quantity,
        int lowStockThreshold,
        LocalDate expiryDate,
        Instant lastUpdated) {
}
