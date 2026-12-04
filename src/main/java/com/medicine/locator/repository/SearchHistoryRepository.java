package com.medicine.locator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.medicine.locator.entity.SearchHistory;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

}