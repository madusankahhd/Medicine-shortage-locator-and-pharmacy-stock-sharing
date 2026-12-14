package com.pharmacy.stock.dto;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public final class Dtos {
    private Dtos() {}
    public record StockRequest(@NotNull Long pharmacyId, @NotNull Long medicineId, @Min(0) int quantity,
                               Integer lowStockThreshold, LocalDate expiryDate) {}
    public record StockUpdateRequest(@Min(0) Integer quantity, @Min(0) Integer lowStockThreshold, LocalDate expiryDate) {}
    /** Used by the stock-sharing service. delta is negative to take stock out, positive to add. */
    public record AdjustRequest(@NotNull Long pharmacyId, @NotNull Long medicineId, int delta, String reason) {}
}
