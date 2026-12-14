package com.pharmacy.userpharmacy.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor
public class Pharmacy {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String name;
    @Column(unique = true) private String licenseNumber;
    private String phone;
    private String email;
    @OneToOne(cascade = CascadeType.ALL) private Address address;
    @Enumerated(EnumType.STRING) private VerificationStatus verificationStatus = VerificationStatus.PENDING;
    private Long ownerId;
    private LocalDateTime createdAt = LocalDateTime.now();
}
