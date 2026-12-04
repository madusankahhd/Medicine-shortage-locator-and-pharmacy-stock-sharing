package pharmacy_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pharmacy_management.entity.user;

public interface UserRepository extends JpaRepository<user, Long> {
}