package com.pharmacy.locator.dto;

public record NearbyPharmacy(
        String pharmacyId,
        String pharmacyName,
        String contactPhone,
        String contactEmail,
        String address,
        String city,
        String district,
        String verificationStatus,
        int medicinesInStock,
        int medicinesLowOrOut) {
}
