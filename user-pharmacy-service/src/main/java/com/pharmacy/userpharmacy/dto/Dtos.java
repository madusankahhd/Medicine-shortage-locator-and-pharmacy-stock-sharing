package com.pharmacy.userpharmacy.dto;
import jakarta.validation.constraints.*;
public final class Dtos {
    private Dtos() {}
    public record PharmacyRequest(@NotBlank String name, String licenseNumber, String phone, String email,
                                  String street, String city, String district, String postalCode,
                                  Double latitude, Double longitude, Long ownerId) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record RegisterRequest(@NotBlank String fullName, @NotBlank @Email String email,
                                  @NotBlank @Size(min = 6) String password, String roleName, Long pharmacyId) {}
    public record LoginResponse(String token, Long userId, String fullName, String role, Long pharmacyId) {}
}
