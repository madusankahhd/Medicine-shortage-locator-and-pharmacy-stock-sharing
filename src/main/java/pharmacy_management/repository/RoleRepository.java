package pharmacy_management.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import pharmacy_management.entity.role;

import java.util.Optional;

public interface RoleRepository extends MongoRepository<role, String> {
    Optional<role> findByRoleName(String roleName);
}