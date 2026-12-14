package com.pharmacy.medicine.repository;
import com.pharmacy.medicine.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface MedicineRepository extends JpaRepository<Medicine, Long> {
    @Query("""
        SELECT m FROM Medicine m
        WHERE (LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))
               OR LOWER(COALESCE(m.genericName, '')) LIKE LOWER(CONCAT('%', :name, '%')))
          AND LOWER(COALESCE(m.brand, '')) LIKE LOWER(CONCAT('%', :brand, '%'))
          AND LOWER(m.category.name) LIKE LOWER(CONCAT('%', :category, '%'))
        ORDER BY m.name
        """)
    List<Medicine> search(@Param("name") String name, @Param("brand") String brand, @Param("category") String category);
}
