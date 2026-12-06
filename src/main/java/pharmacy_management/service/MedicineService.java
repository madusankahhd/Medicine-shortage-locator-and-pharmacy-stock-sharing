package pharmacy_management.service;

import org.springframework.stereotype.Service;
import pharmacy_management.entity.Medicine;
import pharmacy_management.repository.MedicineRepository;

import java.util.List;
import java.util.Optional;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // Add a new medicine
    public Medicine addMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    // Get all medicines
    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    // Get medicine by ID
    public Optional<Medicine> getMedicineById(String medicineId) {
        return medicineRepository.findById(medicineId);
    }

    // Update medicine
    public Optional<Medicine> updateMedicine(String medicineId, Medicine updatedMedicine) {

        return medicineRepository.findById(medicineId).map(existingMedicine -> {

            existingMedicine.setMedicineName(updatedMedicine.getMedicineName());
            existingMedicine.setGenericName(updatedMedicine.getGenericName());
            existingMedicine.setBrandName(updatedMedicine.getBrandName());
            existingMedicine.setCategory(updatedMedicine.getCategory());
            existingMedicine.setStrength(updatedMedicine.getStrength());
            existingMedicine.setDosageForm(updatedMedicine.getDosageForm());
            existingMedicine.setDescription(updatedMedicine.getDescription());

            return medicineRepository.save(existingMedicine);
        });
    }

    // Delete medicine
    public boolean deleteMedicine(String medicineId) {

        if (medicineRepository.existsById(medicineId)) {
            medicineRepository.deleteById(medicineId);
            return true;
        }

        return false;
    }

    // Search by medicine name
    public List<Medicine> searchByMedicineName(String name) {
        return medicineRepository.findByMedicineNameContainingIgnoreCase(name);
    }

    // Search by generic name
    public List<Medicine> searchByGenericName(String name) {
        return medicineRepository.findByGenericNameContainingIgnoreCase(name);
    }

    // Search by brand name
    public List<Medicine> searchByBrandName(String name) {
        return medicineRepository.findByBrandNameContainingIgnoreCase(name);
    }

    // Filter by category
    public List<Medicine> filterByCategory(String category) {
        return medicineRepository.findByCategoryIgnoreCase(category);
    }
}