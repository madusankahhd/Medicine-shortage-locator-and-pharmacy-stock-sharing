package pharmacy_management.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import pharmacy_management.entity.address;

public interface AddressRepository extends MongoRepository<address, String> {
}