package com.pharmacy.userpharmacy.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Table(name = "users") @Data @NoArgsConstructor
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String fullName;
    @Column(unique = true, nullable = false) private String email;
    @JsonIgnore private String passwordHash;
    @ManyToOne(fetch = FetchType.EAGER) private Role role;
    private Long pharmacyId;
    private boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now();
}
