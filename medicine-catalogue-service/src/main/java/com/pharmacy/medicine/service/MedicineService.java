package com.pharmacy.medicine.service;
import com.pharmacy.medicine.dto.MedicineRequest;
import com.pharmacy.medicine.model.*;
import com.pharmacy.medicine.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class MedicineService {
    private final MedicineRepository medicines;
    private final CategoryRepository categories;
    private final ManufacturerRepository manufacturers;

    @Transactional
    public Medicine create(MedicineRequest r) {
        Medicine m = new Medicine();
        m.setMedicineCode("MED-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        apply(m, r);
        return medicines.save(m);
    }

    @Transactional
    public Medicine update(Long id, MedicineRequest r) {
        Medicine m = get(id);
        apply(m, r);
        m.setUpdatedAt(LocalDateTime.now());
        return medicines.save(m);
    }

    public Medicine get(Long id) {
        return medicines.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found"));
    }

    public List<Medicine> all() { return medicines.findAll(Sort.by("name")); }

    public List<Category> allCategories() { return categories.findAll(Sort.by("name")); }

    public List<Medicine> search(String name, String brand, String category) {
        return medicines.search(nz(name), nz(brand), nz(category));
    }

    private static String nz(String s) { return s == null ? "" : s.trim(); }

    private void apply(Medicine m, MedicineRequest r) {
        m.setName(r.name().trim());
        m.setBrand(r.brand());
        m.setGenericName(r.genericName());
        m.setDescription(r.description());
        m.setDosageForm(r.dosageForm());
        m.setStrength(r.strength());
        String cat = r.categoryName().trim();
        m.setCategory(categories.findByNameIgnoreCase(cat).orElseGet(() -> categories.save(new Category(null, cat))));
        if (r.manufacturerName() != null && !r.manufacturerName().isBlank()) {
            String man = r.manufacturerName().trim();
            m.setManufacturer(manufacturers.findByNameIgnoreCase(man)
                .orElseGet(() -> manufacturers.save(new Manufacturer(null, man, r.manufacturerCountry()))));
        }
    }
}
