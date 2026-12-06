
package pharmacy_management.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import pharmacy_management.entity.Medicine;
import pharmacy_management.service.MedicineService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "*")
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    // Add a medicine
    @PostMapping
    public ResponseEntity<Medicine> addMedicine(
            @Valid @RequestBody Medicine medicine) {

        Medicine savedMedicine = medicineService.addMedicine(medicine);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedMedicine);
    }

    // Get all medicines
    @GetMapping
    public ResponseEntity<List<Medicine>> getAllMedicines() {
        return ResponseEntity.ok(medicineService.getAllMedicines());
    }

    // Get medicine by ID
    @GetMapping("/{id}")
    public ResponseEntity<Medicine> getMedicineById(@PathVariable String id) {
        return medicineService.getMedicineById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Update medicine
    @PutMapping("/{id}")
    public ResponseEntity<Medicine> updateMedicine(
            @PathVariable String id,
            @Valid @RequestBody Medicine medicine) {

        return medicineService.updateMedicine(id, medicine)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Delete medicine
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMedicine(@PathVariable String id) {

        if (medicineService.deleteMedicine(id)) {
            return ResponseEntity.ok(
                    Map.of("message", "Medicine deleted successfully"));
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Medicine not found"));
    }

    // Search medicines by medicine name
    @GetMapping("/search")
    public ResponseEntity<List<Medicine>> searchMedicines(
            @RequestParam String name) {

        return ResponseEntity.ok(
                medicineService.searchByMedicineName(name));
    }

    // Filter medicines by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Medicine>> filterByCategory(
            @PathVariable String category) {

        return ResponseEntity.ok(
                medicineService.filterByCategory(category));
    }

    // Search by generic name
    @GetMapping("/search/generic")
    public ResponseEntity<List<Medicine>> searchByGenericName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                medicineService.searchByGenericName(name));
    }

    // Search by brand name
    @GetMapping("/search/brand")
    public ResponseEntity<List<Medicine>> searchByBrandName(
            @RequestParam String name) {

        return ResponseEntity.ok(
                medicineService.searchByBrandName(name));
    }
}
