package com.pharmacy.locator.dto;

import com.pharmacy.locator.entity.AvailabilityStatus;

import java.time.Instant;

// What we send back to the frontend: one medicine at one pharmacy
public record MedicineAvailability(
        String pharmacyId,
        String pharmacyName,
        String contactPhone,
        String contactEmail,
        String address,
        String city,
        String district,
        String medicineId,
        String medicineName,
        int availableQuantity,
        AvailabilityStatus status,
        Instant lastUpdated) {
}
