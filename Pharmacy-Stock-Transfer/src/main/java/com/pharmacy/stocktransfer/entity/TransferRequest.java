
package com.pharmacy.stocktransfer.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Document(collection = "transfer_request")
public class TransferRequest {

    @Id
    private Integer requestId;

    @NotNull
    @Field("requesting_pharmacy_id")
    private Integer requestingPharmacyId;

    @NotNull
    @Field("supplying_pharmacy_id")
    private Integer supplyingPharmacyId;

    @NotNull
    @Field("medicine_id")
    private Integer medicineId;

    @NotNull
    @Min(1)
    @Field("requested_quantity")
    private Integer requestedQuantity;

    @Field("request_date")
    private LocalDateTime requestDate;

    private String status = "PENDING";

    @Field("rejection_reason")
    private String rejectionReason;

    @Field("reserved_stock_id")
    private Integer reservedStockId;

    public TransferRequest() {
    }

    public Integer getRequestId() {
        return requestId;
    }

    public void setRequestId(Integer requestId) {
        this.requestId = requestId;
    }

    public Integer getRequestingPharmacyId() {
        return requestingPharmacyId;
    }

    public void setRequestingPharmacyId(Integer requestingPharmacyId) {
        this.requestingPharmacyId = requestingPharmacyId;
    }

    public Integer getSupplyingPharmacyId() {
        return supplyingPharmacyId;
    }

    public void setSupplyingPharmacyId(Integer supplyingPharmacyId) {
        this.supplyingPharmacyId = supplyingPharmacyId;
    }

    public Integer getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(Integer medicineId) {
        this.medicineId = medicineId;
    }

    public Integer getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(Integer requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public Integer getReservedStockId() {
        return reservedStockId;
    }

    public void setReservedStockId(Integer reservedStockId) {
        this.reservedStockId = reservedStockId;
    }
}
