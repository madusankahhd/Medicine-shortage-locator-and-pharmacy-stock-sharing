package com.pharmacy.sharing.dto;
import com.pharmacy.sharing.model.RequestType;
import jakarta.validation.constraints.*;
public final class Dtos {
    private Dtos() {}
    public record CreateRequest(@NotNull Long requesterPharmacyId, @NotNull Long supplierPharmacyId, @NotNull Long medicineId,
                                @NotNull @Min(1) Integer quantity, RequestType type, String note) {}
    public record ActionRequest(String note) {}
}
