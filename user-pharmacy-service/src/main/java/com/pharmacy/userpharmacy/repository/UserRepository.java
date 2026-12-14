package com.pharmacy.userpharmacy.repository;
import com.pharmacy.userpharmacy.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<User, Long> { Optional<User> findByEmail(String email); }
