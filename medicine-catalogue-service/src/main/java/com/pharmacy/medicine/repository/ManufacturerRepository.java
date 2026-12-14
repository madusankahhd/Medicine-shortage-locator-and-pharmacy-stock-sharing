package com.pharmacy.medicine.repository;
import com.pharmacy.medicine.model.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> { Optional<Manufacturer> findByNameIgnoreCase(String name); }
