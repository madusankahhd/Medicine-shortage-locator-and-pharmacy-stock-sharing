package com.pharmacy.locator.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class LocationSearch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private double latitude;
    private double longitude;
    private double radiusKm;
    private Long medicineId;
    private int resultCount;
    private LocalDateTime searchedAt;
}
