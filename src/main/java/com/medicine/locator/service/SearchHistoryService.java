package com.medicine.locator.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medicine.locator.entity.SearchHistory;
import com.medicine.locator.repository.SearchHistoryRepository;

@Service
public class SearchHistoryService {

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    public SearchHistory saveSearch(SearchHistory searchHistory) {
        return searchHistoryRepository.save(searchHistory);
    }
    public List<SearchHistory> getAllSearchHistory() {
    return searchHistoryRepository.findAll();
}
}