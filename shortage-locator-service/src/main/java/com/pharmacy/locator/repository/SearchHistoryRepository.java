package com.pharmacy.locator.repository;

import com.pharmacy.locator.entity.SearchHistory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SearchHistoryRepository extends MongoRepository<SearchHistory, String> {

    List<SearchHistory> findTop10ByOrderBySearchedAtDesc();

    List<SearchHistory> findTop10ByUserIdOrderBySearchedAtDesc(String userId);
}
