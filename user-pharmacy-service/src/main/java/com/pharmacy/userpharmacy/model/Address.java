package com.pharmacy.userpharmacy.model;
import jakarta.persistence.*;
import lombok.*;
@Entity @Data @NoArgsConstructor
public class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String street;
    private String city;
    private String district;
    private String postalCode;
    private Double latitude;
    private Double longitude;
}
