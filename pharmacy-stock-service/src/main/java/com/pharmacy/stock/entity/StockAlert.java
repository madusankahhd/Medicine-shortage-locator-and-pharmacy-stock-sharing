package com.pharmacy.stock.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;

@Data
@Document(collection = "stock_alerts")
public class StockAlert {
    public enum Type { LOW_STOCK, OUT_OF_STOCK, EXPIRING_SOON, EXPIRED }

    @Id
    private String id;
    private String stockId;
    private String pharmacyId;
    private String medicineId;
    private Type type;
    private String message;
    private boolean resolved;
    private Instant createdAt;

    /** One batch of one medicine held by one pharmacy. */
    @Data
    @Document(collection = "stock")
    @CompoundIndex(name = "pharmacy_medicine_batch", def = "{'pharmacyId':1,'medicineId':1,'batchNumber':1}", unique = true)
    public static class Stock {
        @Id
        private String id;
        private String pharmacyId;     // from pharmacy-management service
        private String medicineId;     // from medicine-catalogue service
        private String medicineName;   // optional, for display
        private String batchNumber;
        private int quantity;
        private int lowStockThreshold;
        private LocalDate expiryDate;
        private StockStatus status;    // derived from quantity + threshold
        private Instant lastUpdated;   // stock update timestamp
        private Instant createdAt;
    }
}
