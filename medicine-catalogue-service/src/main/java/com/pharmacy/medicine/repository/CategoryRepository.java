package com.pharmacy.medicine.repository;
import com.pharmacy.medicine.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CategoryRepository extends JpaRepository<Category, Long> { Optional<Category> findByNameIgnoreCase(String name); }
