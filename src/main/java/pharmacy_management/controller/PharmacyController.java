package pharmacy_management.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pharmacy_management.entity.pharmacy;
import pharmacy_management.service.PharmacyService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pharmacies")
@CrossOrigin(origins = "*")
public class PharmacyController {

    private final PharmacyService pharmacyService;

    public PharmacyController(PharmacyService pharmacyService) {
        this.pharmacyService = pharmacyService;
    }

    @PostMapping
    public ResponseEntity<?> createPharmacy(@RequestBody pharmacy newPharmacy) {
        try {
            pharmacy created = pharmacyService.createPharmacy(newPharmacy);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<pharmacy>> getAllPharmacies() {
        return ResponseEntity.ok(pharmacyService.getAllPharmacies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPharmacyById(@PathVariable("id") String id) {
        return pharmacyService.getPharmacyById(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Pharmacy not found")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePharmacy(@PathVariable("id") String id,
                                            @RequestBody pharmacy updatedPharmacy) {
        return pharmacyService.updatePharmacy(id, updatedPharmacy)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Pharmacy not found")));
    }
}