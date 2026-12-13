package pharmacy_management.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import pharmacy_management.entity.Medicine;

import java.util.List;

public interface MedicineRepository extends MongoRepository<Medicine, String> {

    List<Medicine> findByMedicineNameContainingIgnoreCase(String medicineName);

    List<Medicine> findByGenericNameContainingIgnoreCase(String genericName);

    List<Medicine> findByBrandNameContainingIgnoreCase(String brandName);

    List<Medicine> findByCategoryIgnoreCase(String category);
}