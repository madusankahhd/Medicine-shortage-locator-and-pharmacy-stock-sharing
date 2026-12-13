package com.pharmacy.locator.controller;

import com.pharmacy.locator.dto.MedicineAvailability;
import com.pharmacy.locator.dto.NearbyPharmacy;
import com.pharmacy.locator.dto.SearchRequest;
import com.pharmacy.locator.entity.SearchRecord;
import com.pharmacy.locator.service.LocatorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locator")
@CrossOrigin(origins = "*")
public class LocatorController {

    private final LocatorService locatorService;

    public LocatorController(LocatorService locatorService) {
        this.locatorService = locatorService;
    }

    // /api/locator/search?medicineName=panadol&city=Colombo
    @GetMapping("/search")
    public List<MedicineAvailability> search(@Valid SearchRequest request) {
        return locatorService.searchByName(request);
    }

    @GetMapping("/medicine/{medicineId}")
    public List<MedicineAvailability> searchByMedicineId(@PathVariable String medicineId,
                                                         @RequestParam(required = false) String city,
                                                         @RequestParam(required = false) String district,
                                                         @RequestParam(required = false) String userId) {
        return locatorService.searchByMedicineId(medicineId, city, district, userId);
    }

    // /api/locator/nearby?city=Kandy
    @GetMapping("/nearby")
    public List<NearbyPharmacy> nearby(@RequestParam(required = false) String city,
                                       @RequestParam(required = false) String district,
                                       @RequestParam(required = false) String userId) {
        return locatorService.findNearby(city, district, userId);
    }

    @GetMapping("/shortages")
    public List<MedicineAvailability> shortages(@RequestParam(required = false) String city,
                                                @RequestParam(required = false) String district) {
        return locatorService.findShortages(city, district);
    }

    @GetMapping("/history")
    public List<SearchRecord> history(@RequestParam(required = false) String userId) {
        return locatorService.getHistory(userId);
    }
}
