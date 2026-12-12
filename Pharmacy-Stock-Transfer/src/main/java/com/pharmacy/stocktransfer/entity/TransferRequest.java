
package com.pharmacy.stocktransfer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "transfer_request")
public class TransferRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Integer requestId;

    @NotNull
    @Column(name = "requesting_pharmacy_id", nullable = false)
    private Integer requestingPharmacyId;

    @NotNull
    @Column(name = "supplying_pharmacy_id", nullable = false)
    private Integer supplyingPharmacyId;

    @NotNull
    @Column(name = "medicine_id", nullable = false)
    private Integer medicineId;

    @NotNull
    @Min(1)
    @Column(name = "requested_quantity", nullable = false)
    private Integer requestedQuantity;

    @Column(name = "request_date")
    private LocalDateTime requestDate;

    @Column(name = "status", length = 20)
    private String status = "PENDING";

    @Column(name = "rejection_reason", length = 255)
    private String rejectionReason;

    // Stores the exact stock batch reserved for this request
    @Column(name = "reserved_stock_id")
    private Integer reservedStockId;

    @PrePersist
    protected void onCreate() {
        if (requestDate == null) {
            requestDate = LocalDateTime.now();
        }

        if (status == null) {
            status = "PENDING";
        }
    }

    // Getters and Setters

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
