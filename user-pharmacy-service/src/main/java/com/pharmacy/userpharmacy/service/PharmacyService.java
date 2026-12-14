package com.pharmacy.userpharmacy.service;
import com.pharmacy.userpharmacy.dto.Dtos.PharmacyRequest;
import com.pharmacy.userpharmacy.model.*;
import com.pharmacy.userpharmacy.repository.PharmacyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service @RequiredArgsConstructor
public class PharmacyService {
    private final PharmacyRepository repo;

    @Transactional
    public Pharmacy create(PharmacyRequest r) {
        if (r.licenseNumber() != null && repo.existsByLicenseNumber(r.licenseNumber()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "License number already registered");
        Pharmacy p = new Pharmacy();
        apply(p, r);
        return repo.save(p);
    }

    public List<Pharmacy> list(String city, VerificationStatus status) {
        return repo.findAll().stream()
            .filter(p -> city == null || city.isBlank()
                || (p.getAddress() != null && city.equalsIgnoreCase(p.getAddress().getCity())))
            .filter(p -> status == null || p.getVerificationStatus() == status)
            .toList();
    }

    public Pharmacy get(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pharmacy not found"));
    }

    @Transactional
    public Pharmacy update(Long id, PharmacyRequest r) {
        Pharmacy p = get(id);
        apply(p, r);
        return repo.save(p);
    }

    @Transactional
    public Pharmacy setStatus(Long id, VerificationStatus status) {
        Pharmacy p = get(id);
        p.setVerificationStatus(status);
        return repo.save(p);
    }

    private void apply(Pharmacy p, PharmacyRequest r) {
        p.setName(r.name());
        p.setLicenseNumber(r.licenseNumber());
        p.setPhone(r.phone());
        p.setEmail(r.email());
        if (r.ownerId() != null) p.setOwnerId(r.ownerId());
        Address a = p.getAddress() == null ? new Address() : p.getAddress();
        a.setStreet(r.street()); a.setCity(r.city()); a.setDistrict(r.district());
        a.setPostalCode(r.postalCode()); a.setLatitude(r.latitude()); a.setLongitude(r.longitude());
        p.setAddress(a);
    }
}
