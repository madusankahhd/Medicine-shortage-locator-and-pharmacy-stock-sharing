package com.pharmacy.locator.service;

import com.pharmacy.locator.client.PharmacyClient;
import com.pharmacy.locator.client.StockClient;
import com.pharmacy.locator.dto.MedicineAvailability;
import com.pharmacy.locator.dto.NearbyPharmacy;
import com.pharmacy.locator.dto.PharmacyDto;
import com.pharmacy.locator.dto.SearchRequest;
import com.pharmacy.locator.dto.StockDto;
import com.pharmacy.locator.entity.AvailabilityStatus;
import com.pharmacy.locator.entity.LocationSearch;
import com.pharmacy.locator.entity.SearchHistory;
import com.pharmacy.locator.entity.SearchRecord;
import com.pharmacy.locator.repository.LocationSearchRepository;
import com.pharmacy.locator.repository.SearchHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class LocatorService {

    private final PharmacyClient pharmacyClient;
    private final StockClient stockClient;
    private final SearchHistoryRepository searchHistoryRepository;
    private final LocationSearchRepository locationSearchRepository;

    public LocatorService(PharmacyClient pharmacyClient, StockClient stockClient,
                          SearchHistoryRepository searchHistoryRepository,
                          LocationSearchRepository locationSearchRepository) {
        this.pharmacyClient = pharmacyClient;
        this.stockClient = stockClient;
        this.searchHistoryRepository = searchHistoryRepository;
        this.locationSearchRepository = locationSearchRepository;
    }

    // Search a medicine by name in all pharmacies (or only in one city / district)
    public List<MedicineAvailability> searchByName(SearchRequest request) {
        String name = request.getMedicineName().trim().toLowerCase();
        List<MedicineAvailability> results = new ArrayList<>();

        for (PharmacyDto pharmacy : getPharmaciesInArea(request.getCity(), request.getDistrict())) {
            List<StockDto> matching = new ArrayList<>();
            for (StockDto stock : stockClient.getStockByPharmacy(pharmacy.pharmacyId())) {
                if (stock.medicineName() != null && stock.medicineName().toLowerCase().contains(name)) {
                    matching.add(stock);
                }
            }
            results.addAll(groupByMedicine(pharmacy, matching));
        }

        results.removeIf(r -> r.availableQuantity() < request.getMinQuantity());
        sortBestFirst(results);

        SearchHistory history = new SearchHistory();
        history.setMedicineName(request.getMedicineName().trim());
        saveSearch(history, request.getUserId(), request.getCity(), request.getDistrict(), results.size());
        return results;
    }

    // Find all pharmacies that have a medicine with this id
    public List<MedicineAvailability> searchByMedicineId(String medicineId, String city, String district, String userId) {
        Map<String, PharmacyDto> pharmacies = pharmaciesById(city, district);

        Map<String, List<StockDto>> stockPerPharmacy = new HashMap<>();
        for (StockDto stock : stockClient.getStockByMedicine(medicineId)) {
            stockPerPharmacy.computeIfAbsent(stock.pharmacyId(), k -> new ArrayList<>()).add(stock);
        }

        List<MedicineAvailability> results = new ArrayList<>();
        for (String pharmacyId : stockPerPharmacy.keySet()) {
            PharmacyDto pharmacy = pharmacies.get(pharmacyId);
            if (pharmacy != null) {
                results.add(toAvailability(pharmacy, stockPerPharmacy.get(pharmacyId)));
            }
        }
        sortBestFirst(results);

        SearchHistory history = new SearchHistory();
        history.setMedicineId(medicineId);
        saveSearch(history, userId, city, district, results.size());
        return results;
    }

    // Pharmacies in a city or district, with how many medicines they have in stock
    public List<NearbyPharmacy> findNearby(String city, String district, String userId) {
        if (isEmpty(city) && isEmpty(district)) {
            throw new IllegalArgumentException("city or district is required");
        }

        List<NearbyPharmacy> results = new ArrayList<>();
        for (PharmacyDto pharmacy : getPharmaciesInArea(city, district)) {
            int inStock = 0;
            int lowOrOut = 0;
            for (MedicineAvailability item : groupByMedicine(pharmacy, stockClient.getStockByPharmacy(pharmacy.pharmacyId()))) {
                if (item.status() == AvailabilityStatus.IN_STOCK) {
                    inStock++;
                } else {
                    lowOrOut++;
                }
            }
            results.add(new NearbyPharmacy(pharmacy.pharmacyId(), pharmacy.pharmacyName(), pharmacy.contactPhone(),
                    pharmacy.contactEmail(), pharmacy.getFullAddress(), pharmacy.getCity(), pharmacy.getDistrict(),
                    pharmacy.verificationStatus(), inStock, lowOrOut));
        }
        results.sort(Comparator.comparingInt(NearbyPharmacy::medicinesInStock).reversed());

        saveSearch(new LocationSearch(), userId, city, district, results.size());
        return results;
    }

    // Medicines that are low or out of stock, with the pharmacy contact details
    public List<MedicineAvailability> findShortages(String city, String district) {
        Map<String, PharmacyDto> pharmacies = pharmaciesById(city, district);
        List<MedicineAvailability> results = new ArrayList<>();

        for (StockDto stock : stockClient.getLowStock()) {
            PharmacyDto pharmacy = pharmacies.get(stock.pharmacyId());
            if (pharmacy != null) {
                results.add(toAvailability(pharmacy, List.of(stock)));
            }
        }
        // out of stock first
        results.sort(Comparator.comparing(MedicineAvailability::status).reversed());
        return results;
    }

    public List<SearchRecord> getHistory(String userId) {
        List<SearchRecord> all = new ArrayList<>();
        if (isEmpty(userId)) {
            all.addAll(searchHistoryRepository.findTop10ByOrderBySearchedAtDesc());
            all.addAll(locationSearchRepository.findTop10ByOrderBySearchedAtDesc());
        } else {
            all.addAll(searchHistoryRepository.findTop10ByUserIdOrderBySearchedAtDesc(userId));
            all.addAll(locationSearchRepository.findTop10ByUserIdOrderBySearchedAtDesc(userId));
        }
        all.sort(Comparator.comparing(SearchRecord::getSearchedAt).reversed());
        return all;
    }

    // ---------- helper methods ----------

    private List<PharmacyDto> getPharmaciesInArea(String city, String district) {
        List<PharmacyDto> result = new ArrayList<>();
        for (PharmacyDto pharmacy : pharmacyClient.getAllPharmacies()) {
            boolean cityOk = isEmpty(city) || city.trim().equalsIgnoreCase(pharmacy.getCity());
            boolean districtOk = isEmpty(district) || district.trim().equalsIgnoreCase(pharmacy.getDistrict());
            if (cityOk && districtOk) {
                result.add(pharmacy);
            }
        }
        return result;
    }

    private Map<String, PharmacyDto> pharmaciesById(String city, String district) {
        Map<String, PharmacyDto> map = new HashMap<>();
        for (PharmacyDto pharmacy : getPharmaciesInArea(city, district)) {
            map.put(pharmacy.pharmacyId(), pharmacy);
        }
        return map;
    }

    // A pharmacy can have many batches of the same medicine, so add them together
    private List<MedicineAvailability> groupByMedicine(PharmacyDto pharmacy, List<StockDto> stockList) {
        Map<String, List<StockDto>> byMedicine = new LinkedHashMap<>();
        for (StockDto stock : stockList) {
            byMedicine.computeIfAbsent(stock.medicineId(), k -> new ArrayList<>()).add(stock);
        }
        List<MedicineAvailability> result = new ArrayList<>();
        for (List<StockDto> batches : byMedicine.values()) {
            result.add(toAvailability(pharmacy, batches));
        }
        return result;
    }

    MedicineAvailability toAvailability(PharmacyDto pharmacy, List<StockDto> batches) {
        int quantity = 0;
        int threshold = 0;
        Instant lastUpdated = null;
        LocalDate today = LocalDate.now();

        for (StockDto batch : batches) {
            // expired batches can't be sold, so we don't count them
            boolean expired = batch.expiryDate() != null && batch.expiryDate().isBefore(today);
            if (!expired) {
                quantity += batch.quantity();
            }
            threshold = Math.max(threshold, batch.lowStockThreshold());
            if (lastUpdated == null || (batch.lastUpdated() != null && batch.lastUpdated().isAfter(lastUpdated))) {
                lastUpdated = batch.lastUpdated();
            }
        }

        StockDto first = batches.get(0);
        return new MedicineAvailability(pharmacy.pharmacyId(), pharmacy.pharmacyName(), pharmacy.contactPhone(),
                pharmacy.contactEmail(), pharmacy.getFullAddress(), pharmacy.getCity(), pharmacy.getDistrict(),
                first.medicineId(), first.medicineName(), quantity, getStatus(quantity, threshold), lastUpdated);
    }

    AvailabilityStatus getStatus(int quantity, int threshold) {
        if (quantity <= 0) {
            return AvailabilityStatus.OUT_OF_STOCK;
        } else if (quantity <= threshold) {
            return AvailabilityStatus.LOW_STOCK;
        }
        return AvailabilityStatus.IN_STOCK;
    }

    // in stock first, then the pharmacy with the most units
    private void sortBestFirst(List<MedicineAvailability> list) {
        list.sort(Comparator.comparing(MedicineAvailability::status)
                .thenComparing(MedicineAvailability::availableQuantity, Comparator.reverseOrder()));
    }

    private void saveSearch(SearchRecord search, String userId, String city, String district, int resultCount) {
        search.setUserId(userId);
        search.setCity(city);
        search.setDistrict(district);
        search.setResultCount(resultCount);
        search.setSearchedAt(LocalDateTime.now());
        if (search instanceof SearchHistory) {
            searchHistoryRepository.save((SearchHistory) search);
        } else {
            locationSearchRepository.save((LocationSearch) search);
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }
}
