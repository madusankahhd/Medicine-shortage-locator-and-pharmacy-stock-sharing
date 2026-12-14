package com.pharmacy.stock.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class StockHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long stockId;
    private Long pharmacyId;
    private Long medicineId;
    private int oldQuantity;
    private int newQuantity;
    private String action;
    private LocalDateTime changedAt;
}
