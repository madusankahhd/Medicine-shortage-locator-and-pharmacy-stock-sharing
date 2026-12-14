package com.pharmacy.locator.service;
import com.pharmacy.locator.dto.Dtos.*;
import com.pharmacy.locator.model.*;
import com.pharmacy.locator.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class LocatorService {
    private final RemoteClient remote;
    private final SearchRequestRepository requests;
    private final SearchHistoryRepository histories;
    private final LocationSearchRepository locations;

    /** Search by medicine name. If userId is given and nothing is in stock, the user is notified on restock. */
    @Transactional
    public List<MedicineAvailability> search(String name, String city, Long userId) {
        Map<Long, PharmacyDto> idx = pharmacyIndex(city);
        List<MedicineAvailability> out = remote.searchMedicines(name).stream().limit(10).map(m -> availability(m, idx)).toList();
        histories.save(new SearchHistory(null, userId, name, city, out.size(), LocalDateTime.now()));
        if (userId != null)
            out.stream().filter(a -> !a.available()).forEach(a -> track(userId, a.medicineId(), a.medicineName(), city));
        return out;
    }

    public MedicineAvailability medicine(Long medicineId, String city) {
        return availability(remote.medicine(medicineId), pharmacyIndex(city));
    }

    /** Pharmacies within radiusKm of a point, nearest first; optionally with stock of one medicine. */
    @Transactional
    public List<PharmacyAvailability> nearby(double lat, double lng, double radiusKm, Long medicineId) {
        Map<Long, StockDto> stockByPharmacy = medicineId == null ? Map.of()
            : remote.stockForMedicine(medicineId).stream().collect(Collectors.toMap(StockDto::pharmacyId, s -> s, (a, b) -> a));
        List<PharmacyAvailability> out = new ArrayList<>();
        for (PharmacyDto p : remote.pharmacies()) {
            AddressDto a = p.address();
            if (a == null || a.latitude() == null || a.longitude() == null) continue;
            double d = distanceKm(lat, lng, a.latitude(), a.longitude());
            if (d > radiusKm) continue;
            out.add(toAvailability(p, stockByPharmacy.get(p.id()), Math.round(d * 10) / 10.0));
        }
        out.sort(Comparator.comparing(PharmacyAvailability::distanceKm));
        locations.save(new LocationSearch(null, lat, lng, radiusKm, medicineId, out.size(), LocalDateTime.now()));
        return out;
    }

    /** Medicines that are low or out of stock across verified pharmacies. */
    public List<ShortageItem> shortages(String city) {
        Map<Long, PharmacyDto> idx = pharmacyIndex(city);
        return remote.lowStock().stream().filter(s -> idx.containsKey(s.pharmacyId()))
            .map(s -> {
                PharmacyDto p = idx.get(s.pharmacyId());
                return new ShortageItem(s.medicineId(), s.medicineName(), s.pharmacyId(), p.name(), p.phone(),
                    s.quantity(), s.status(), s.lastUpdated());
            }).toList();
    }

    public List<SearchHistory> history() { return histories.findTop50ByOrderBySearchedAtDesc(); }

    /** Called by the stock service when a medicine becomes available again. */
    @Transactional
    public int restocked(Long medicineId) {
        List<SearchRequest> waiting = requests.findByMedicineIdAndStatus(medicineId, SearchStatus.UNAVAILABLE);
        for (SearchRequest r : waiting) {
            remote.notifyUser(r.getUserId(), "Medicine available", r.getMedicineName() + " is now available at a pharmacy near you.");
            r.setStatus(SearchStatus.FULFILLED);
        }
        requests.saveAll(waiting);
        return waiting.size();
    }

    // ---- helpers ----
    private void track(Long userId, Long medicineId, String name, String city) {
        if (!requests.existsByUserIdAndMedicineIdAndStatus(userId, medicineId, SearchStatus.UNAVAILABLE))
            requests.save(new SearchRequest(null, userId, medicineId, name, city, SearchStatus.UNAVAILABLE, LocalDateTime.now()));
    }

    private Map<Long, PharmacyDto> pharmacyIndex(String city) {
        return remote.pharmacies().stream()
            .filter(p -> city == null || city.isBlank() || (p.address() != null && city.equalsIgnoreCase(p.address().city())))
            .collect(Collectors.toMap(PharmacyDto::id, p -> p, (a, b) -> a));
    }

    private MedicineAvailability availability(MedicineDto m, Map<Long, PharmacyDto> idx) {
        List<PharmacyAvailability> list = remote.stockForMedicine(m.id()).stream()
            .filter(s -> idx.containsKey(s.pharmacyId()))
            .map(s -> toAvailability(idx.get(s.pharmacyId()), s, null))
            .sorted(Comparator.comparing(PharmacyAvailability::quantity, Comparator.nullsLast(Comparator.reverseOrder())))
            .toList();
        boolean available = list.stream().anyMatch(p -> p.quantity() != null && p.quantity() > 0);
        return new MedicineAvailability(m.id(), m.name(), m.brand(), m.genericName(), available, list);
    }

    private PharmacyAvailability toAvailability(PharmacyDto p, StockDto s, Double distance) {
        return new PharmacyAvailability(p.id(), p.name(), p.phone(), p.email(), p.address(),
            s == null ? null : s.quantity(), s == null ? "NOT_STOCKED" : s.status(),
            s == null ? null : s.lastUpdated(), s == null ? null : s.expiryDate(), distance);
    }

    static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0, dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
