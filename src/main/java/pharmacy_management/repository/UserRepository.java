package pharmacy_management.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import pharmacy_management.entity.user;

import java.util.Optional;

public interface UserRepository extends MongoRepository<user, String> {
    Optional<user> findByEmail(String email);
    boolean existsByEmail(String email);
}