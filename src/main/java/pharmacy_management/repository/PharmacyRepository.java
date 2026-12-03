package pharmacy_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pharmacy_management.entity.pharmacy;

public interface PharmacyRepository extends JpaRepository<pharmacy, Long> {
}