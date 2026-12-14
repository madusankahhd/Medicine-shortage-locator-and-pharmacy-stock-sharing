package com.pharmacy.locator.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
/** A user's unmet search: the user is notified when the medicine is restocked. */
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class SearchRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private Long medicineId;
    private String medicineName;
    private String city;
    @Enumerated(EnumType.STRING) private SearchStatus status;
    private LocalDateTime createdAt;
}
