package com.pharmacy.stock.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class StockRequest {
    @NotBlank(message = "pharmacyId is required")
    private String pharmacyId;
    @NotBlank(message = "medicineId is required")
    private String medicineId;
    private String medicineName;
    @NotBlank(message = "batchNumber is required")
    private String batchNumber;
    @NotNull(message = "quantity is required")
    @Min(value = 0, message = "quantity cannot be negative")
    private Integer quantity;
    @Min(value = 0, message = "lowStockThreshold cannot be negative")
    private Integer lowStockThreshold;   // optional, defaults to stock.default-low-threshold
    @NotNull(message = "expiryDate is required")
    private LocalDate expiryDate;
}
