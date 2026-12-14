package com.pharmacy.medicine.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor
public class Medicine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true, nullable = false) private String medicineCode; // unique identifier, e.g. MED-1A2B3C4D
    @Column(nullable = false) private String name;
    private String brand;
    private String genericName;
    @Column(length = 1000) private String description;
    private String dosageForm;
    private String strength;
    @ManyToOne(fetch = FetchType.EAGER, optional = false) private Category category;
    @ManyToOne(fetch = FetchType.EAGER) private Manufacturer manufacturer;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
