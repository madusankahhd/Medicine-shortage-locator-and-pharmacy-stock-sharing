package com.pharmacy.locator.controller;
import com.pharmacy.locator.dto.Dtos.*;
import com.pharmacy.locator.model.SearchHistory;
import com.pharmacy.locator.service.LocatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController @RequestMapping("/api/locator") @RequiredArgsConstructor
public class LocatorController {
    private final LocatorService service;

    @GetMapping("/search")
    public List<MedicineAvailability> search(@RequestParam String name,
                                             @RequestParam(required = false) String city,
                                             @RequestParam(required = false) Long userId) {
        return service.search(name, city, userId);
    }

    @GetMapping("/medicine/{medicineId}")
    public MedicineAvailability medicine(@PathVariable Long medicineId, @RequestParam(required = false) String city) {
        return service.medicine(medicineId, city);
    }

    @GetMapping("/nearby")
    public List<PharmacyAvailability> nearby(@RequestParam double lat, @RequestParam double lng,
                                             @RequestParam(defaultValue = "10") double radiusKm,
                                             @RequestParam(required = false) Long medicineId) {
        return service.nearby(lat, lng, radiusKm, medicineId);
    }

    @GetMapping("/shortages")
    public List<ShortageItem> shortages(@RequestParam(required = false) String city) { return service.shortages(city); }

    @GetMapping("/history")
    public List<SearchHistory> history() { return service.history(); }

    /** Internal: called by the stock service. */
    @PostMapping("/internal/restocked")
    public Map<String, Object> restocked(@RequestParam Long medicineId) {
        return Map.of("usersNotified", service.restocked(medicineId));
    }
}
