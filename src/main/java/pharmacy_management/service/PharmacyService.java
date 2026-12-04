package pharmacy_management.service;

import org.springframework.stereotype.Service;
import pharmacy_management.entity.pharmacy;
import pharmacy_management.repository.PharmacyRepository;

import java.util.List;
import java.util.Optional;

@Service
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;

    public PharmacyService(PharmacyRepository pharmacyRepository) {
        this.pharmacyRepository = pharmacyRepository;
    }

    public pharmacy createPharmacy(pharmacy newPharmacy) {
        if (newPharmacy.getLicenseNumber() != null &&
                pharmacyRepository.existsByLicenseNumber(newPharmacy.getLicenseNumber())) {
            throw new RuntimeException("License number already exists");
        }
        if (newPharmacy.getVerificationStatus() == null || newPharmacy.getVerificationStatus().isBlank()) {
            newPharmacy.setVerificationStatus("PENDING");
        }
        return pharmacyRepository.save(newPharmacy);
    }

    public List<pharmacy> getAllPharmacies() {
        return pharmacyRepository.findAll();
    }

    public Optional<pharmacy> getPharmacyById(String pharmacyId) {
        return pharmacyRepository.findById(pharmacyId);
    }

    public Optional<pharmacy> updatePharmacy(String pharmacyId, pharmacy updatedDetails) {
        return pharmacyRepository.findById(pharmacyId).map(existing -> {
            if (updatedDetails.getPharmacyName() != null) {
                existing.setPharmacyName(updatedDetails.getPharmacyName());
            }
            if (updatedDetails.getLicenseNumber() != null) {
                existing.setLicenseNumber(updatedDetails.getLicenseNumber());
            }
            if (updatedDetails.getContactPhone() != null) {
                existing.setContactPhone(updatedDetails.getContactPhone());
            }
            if (updatedDetails.getContactEmail() != null) {
                existing.setContactEmail(updatedDetails.getContactEmail());
            }
            if (updatedDetails.getOwnerId() != null) {
                existing.setOwnerId(updatedDetails.getOwnerId());
            }
            if (updatedDetails.getVerificationStatus() != null) {
                existing.setVerificationStatus(updatedDetails.getVerificationStatus());
            }
            if (updatedDetails.getAddress() != null) {
                existing.setAddress(updatedDetails.getAddress());
            }
            return pharmacyRepository.save(existing);
        });
    }
}