package com.pharmacy.locator.repository;
import com.pharmacy.locator.model.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    List<SearchHistory> findTop50ByOrderBySearchedAtDesc();
}
