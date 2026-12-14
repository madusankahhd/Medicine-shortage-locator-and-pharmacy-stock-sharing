package com.pharmacy.sharing.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor
public class StockRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long requesterPharmacyId;
    private Long supplierPharmacyId;
    private Long medicineId;
    private int quantity;
    @Enumerated(EnumType.STRING) private RequestType type;
    @Enumerated(EnumType.STRING) private RequestStatus status = RequestStatus.PENDING;
    private String note;
    private String responseNote;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
