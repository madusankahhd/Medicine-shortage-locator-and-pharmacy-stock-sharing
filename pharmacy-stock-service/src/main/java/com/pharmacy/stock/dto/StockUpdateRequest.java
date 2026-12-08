package com.pharmacy.stock.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

import java.time.LocalDate;

/** All fields optional: only the ones sent are changed. */
@Data
public class StockUpdateRequest {
    @Min(value = 0, message = "quantity cannot be negative")
    private Integer quantity;
    @Min(value = 0, message = "lowStockThreshold cannot be negative")
    private Integer lowStockThreshold;
    private LocalDate expiryDate;
}
