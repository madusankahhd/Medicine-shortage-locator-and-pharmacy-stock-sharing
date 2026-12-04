package pharmacy_management.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import pharmacy_management.entity.pharmacy;

import java.util.List;

public interface PharmacyRepository extends MongoRepository<pharmacy, String> {
    List<pharmacy> findByVerificationStatus(String verificationStatus);
    List<pharmacy> findByOwnerId(String ownerId);
    boolean existsByLicenseNumber(String licenseNumber);
}