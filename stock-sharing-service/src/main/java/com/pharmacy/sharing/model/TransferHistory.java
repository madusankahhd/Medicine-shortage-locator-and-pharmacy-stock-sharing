package com.pharmacy.sharing.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor
public class TransferHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long requestId;
    private Long transferId;
    private String action;
    private String fromStatus;
    private String toStatus;
    private Long actorPharmacyId;
    private String details;
    private LocalDateTime createdAt = LocalDateTime.now();
}
