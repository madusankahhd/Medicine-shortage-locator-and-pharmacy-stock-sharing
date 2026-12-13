package com.pharmacy.locator.entity;

import org.springframework.data.mongodb.core.mapping.Document;

// Saved when someone looks for pharmacies in a city / district
@Document(collection = "location_searches")
public class LocationSearch extends SearchRecord {

    @Override
    public String getSearchType() {
        return "LOCATION";
    }
}
