package com.pharmacy.locator.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Query parameters for GET /api/locator/search
public class SearchRequest {

    @NotBlank(message = "medicineName is required")
    @Size(min = 2, message = "medicineName must have at least 2 characters")
    private String medicineName;

    private String city;
    private String district;

    @Min(value = 0, message = "minQuantity cannot be negative")
    private int minQuantity;

    private String userId;

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(int minQuantity) {
        this.minQuantity = minQuantity;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
