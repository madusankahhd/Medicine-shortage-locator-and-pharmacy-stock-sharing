package com.pharmacy.stock.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor
public class Stock {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private Long pharmacyId;
    @Column(nullable = false) private Long medicineId;
    private String medicineName;
    private int quantity;
    private int lowStockThreshold = 10;
    private LocalDate expiryDate;
    private LocalDateTime lastUpdated = LocalDateTime.now();

    /** AVAILABLE, LOW_STOCK or OUT_OF_STOCK (derived, included in JSON). */
    public String getStatus() {
        if (quantity <= 0) return "OUT_OF_STOCK";
        return quantity <= lowStockThreshold ? "LOW_STOCK" : "AVAILABLE";
    }
}
