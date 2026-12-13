package com.pharmacy.stock.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Document(collection = "stock_history")
public class StockHistory {
    public enum Action { ADDED, UPDATED, REMOVED }

    @Id
    private String id;
    private String stockId;
    private String pharmacyId;
    private String medicineId;
    private Action action;
    private Integer oldQuantity;
    private Integer newQuantity;
    private Instant timestamp;
}
