package com.pharmacy.locator.repository;
import com.pharmacy.locator.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SearchRequestRepository extends JpaRepository<SearchRequest, Long> {
    List<SearchRequest> findByMedicineIdAndStatus(Long medicineId, SearchStatus status);
    boolean existsByUserIdAndMedicineIdAndStatus(Long userId, Long medicineId, SearchStatus status);
}
