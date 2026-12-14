package com.pharmacy.locator.dto;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
/** Shapes of data received from other services (first group) and returned by this service (second group). */
public final class Dtos {
    private Dtos() {}
    public record MedicineDto(Long id, String medicineCode, String name, String brand, String genericName) {}
    public record AddressDto(String street, String city, String district, Double latitude, Double longitude) {}
    public record PharmacyDto(Long id, String name, String phone, String email, AddressDto address) {}
    public record StockDto(Long id, Long pharmacyId, Long medicineId, String medicineName, int quantity,
                           int lowStockThreshold, LocalDate expiryDate, LocalDateTime lastUpdated, String status) {}

    public record PharmacyAvailability(Long pharmacyId, String pharmacyName, String phone, String email, AddressDto address,
                                       Integer quantity, String stockStatus, LocalDateTime lastUpdated,
                                       LocalDate expiryDate, Double distanceKm) {}
    public record MedicineAvailability(Long medicineId, String medicineName, String brand, String genericName,
                                       boolean available, List<PharmacyAvailability> pharmacies) {}
    public record ShortageItem(Long medicineId, String medicineName, Long pharmacyId, String pharmacyName,
                               String pharmacyPhone, int quantity, String status, LocalDateTime lastUpdated) {}
}
