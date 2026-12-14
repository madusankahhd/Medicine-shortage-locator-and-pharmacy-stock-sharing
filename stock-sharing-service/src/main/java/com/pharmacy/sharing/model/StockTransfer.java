package com.pharmacy.sharing.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor
public class StockTransfer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long requestId;
    private Long fromPharmacyId;
    private Long toPharmacyId;
    private Long medicineId;
    private int quantity;
    @Enumerated(EnumType.STRING) private TransferStatus status = TransferStatus.PENDING;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime completedAt;
}
