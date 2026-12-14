package com.pharmacy.userpharmacy.controller;
import com.pharmacy.userpharmacy.dto.Dtos.PharmacyRequest;
import com.pharmacy.userpharmacy.model.*;
import com.pharmacy.userpharmacy.service.PharmacyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/pharmacies") @RequiredArgsConstructor
public class PharmacyController {
    private final PharmacyService service;

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Pharmacy create(@Valid @RequestBody PharmacyRequest r) { return service.create(r); }

    @GetMapping
    public List<Pharmacy> list(@RequestParam(required = false) String city,
                               @RequestParam(required = false) VerificationStatus status) {
        return service.list(city, status);
    }

    @GetMapping("/{id}")
    public Pharmacy get(@PathVariable Long id) { return service.get(id); }

    @PutMapping("/{id}")
    public Pharmacy update(@PathVariable Long id, @Valid @RequestBody PharmacyRequest r) { return service.update(id, r); }

    /** Admin action: set verification status (PENDING / VERIFIED / REJECTED). */
    @PutMapping("/{id}/verify")
    public Pharmacy verify(@PathVariable Long id, @RequestParam VerificationStatus status) { return service.setStatus(id, status); }
}
