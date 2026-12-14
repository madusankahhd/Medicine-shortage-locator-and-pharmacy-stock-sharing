package com.pharmacy.locator.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor @AllArgsConstructor
public class SearchHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long userId;
    private String query;
    private String city;
    private int resultCount;
    private LocalDateTime searchedAt;
}
