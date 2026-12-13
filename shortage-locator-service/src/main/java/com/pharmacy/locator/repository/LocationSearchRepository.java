package com.pharmacy.locator.repository;

import com.pharmacy.locator.entity.LocationSearch;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LocationSearchRepository extends MongoRepository<LocationSearch, String> {

    List<LocationSearch> findTop10ByOrderBySearchedAtDesc();

    List<LocationSearch> findTop10ByUserIdOrderBySearchedAtDesc(String userId);
}
