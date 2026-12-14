package com.pharmacy.stock.service;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor
public class ExpiryScheduler {
    private final StockService service;
    @Scheduled(cron = "0 0 6 * * *")
    public void run() { service.scanExpiring(); }
}
