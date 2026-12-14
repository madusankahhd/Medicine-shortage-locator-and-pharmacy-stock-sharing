package com.pharmacy.stock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication
@EnableScheduling
public class PharmacyStockApplication {
    public static void main(String[] args) {
        SpringApplication.run(PharmacyStockApplication.class, args);
    }
}
