package com.pharmacy.userpharmacy.repository;
import com.pharmacy.userpharmacy.model.Pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PharmacyRepository extends JpaRepository<Pharmacy, Long> { boolean existsByLicenseNumber(String licenseNumber); }
