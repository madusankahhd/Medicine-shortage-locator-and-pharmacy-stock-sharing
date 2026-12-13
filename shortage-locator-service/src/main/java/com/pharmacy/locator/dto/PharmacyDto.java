package com.pharmacy.locator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Pharmacy details we get from the pharmacy service (GET /api/pharmacies)
@JsonIgnoreProperties(ignoreUnknown = true)
public record PharmacyDto(
        String pharmacyId,
        String pharmacyName,
        String contactPhone,
        String contactEmail,
        String verificationStatus,
        AddressDto address) {

    public String getCity() {
        return address == null ? null : address.city();
    }

    public String getDistrict() {
        return address == null ? null : address.district();
    }

    public String getFullAddress() {
        if (address == null) {
            return "";
        }
        if (address.street() == null || address.street().isBlank()) {
            return address.city() == null ? "" : address.city();
        }
        return address.street() + ", " + address.city();
    }
}
