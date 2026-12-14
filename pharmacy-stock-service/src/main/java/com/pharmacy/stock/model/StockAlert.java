package com.pharmacy.stock.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class StockAlert {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long stockId;
    private Long pharmacyId;
    private Long medicineId;
    @Enumerated(EnumType.STRING) private AlertType type;
    private String message;
    private boolean resolved;
    private LocalDateTime createdAt;
}
