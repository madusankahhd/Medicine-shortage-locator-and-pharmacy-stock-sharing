package com.pharmacy.locator.entity;

import org.springframework.data.mongodb.core.mapping.Document;

// Saved when someone searches for a medicine (by name or by id)
@Document(collection = "search_history")
public class SearchHistory extends SearchRecord {

    private String medicineName;
    private String medicineId;

    @Override
    public String getSearchType() {
        if (medicineId != null) {
            return "MEDICINE_ID";
        }
        return "MEDICINE_NAME";
    }

    public String getMedicineName() {
        return medicineName;
    }

    public void setMedicineName(String medicineName) {
        this.medicineName = medicineName;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(String medicineId) {
        this.medicineId = medicineId;
    }
}
