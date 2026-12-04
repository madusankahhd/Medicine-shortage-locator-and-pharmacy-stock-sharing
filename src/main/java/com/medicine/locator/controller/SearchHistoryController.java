package com.medicine.locator.controller;

import com.medicine.locator.entity.SearchHistory;
import com.medicine.locator.service.SearchHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search-history")
@CrossOrigin(origins = "*")
public class SearchHistoryController {

    @Autowired
    private SearchHistoryService searchHistoryService;

    @GetMapping
    public List<SearchHistory> getAllSearchHistory() {
        return searchHistoryService.getAllSearchHistory();
    }
}