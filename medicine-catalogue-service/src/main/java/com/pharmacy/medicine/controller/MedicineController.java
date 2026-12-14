package com.pharmacy.medicine.controller;
import com.pharmacy.medicine.dto.MedicineRequest;
import com.pharmacy.medicine.model.*;
import com.pharmacy.medicine.service.MedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/medicines") @RequiredArgsConstructor
public class MedicineController {
    private final MedicineService service;

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Medicine create(@Valid @RequestBody MedicineRequest r) { return service.create(r); }

    @GetMapping
    public List<Medicine> all() { return service.all(); }

    @GetMapping("/{id}")
    public Medicine get(@PathVariable Long id) { return service.get(id); }

    /** Search by name (matches brand-name or generic name), brand and/or category. All parameters optional. */
    @GetMapping("/search")
    public List<Medicine> search(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) String brand,
                                 @RequestParam(required = false) String category) {
        return service.search(name, brand, category);
    }

    @GetMapping("/categories")
    public List<Category> categories() { return service.allCategories(); }

    @PutMapping("/{id}")
    public Medicine update(@PathVariable Long id, @Valid @RequestBody MedicineRequest r) { return service.update(id, r); }
}
