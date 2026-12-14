package com.pharmacy.userpharmacy.config;
import com.pharmacy.userpharmacy.model.*;
import com.pharmacy.userpharmacy.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.util.List;

/** Seeds roles, a default admin and three verified demo pharmacies. */
@Component @RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final RoleRepository roles;
    private final UserRepository users;
    private final PharmacyRepository pharmacies;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        for (String n : List.of("ADMIN", "PHARMACY_OWNER", "USER"))
            if (roles.findByName(n).isEmpty()) roles.save(new Role(null, n));
        if (users.findByEmail("admin@pharmacy.lk").isEmpty()) {
            User u = new User();
            u.setFullName("System Admin"); u.setEmail("admin@pharmacy.lk");
            u.setPasswordHash(encoder.encode("Admin@123"));
            u.setRole(roles.findByName("ADMIN").orElseThrow());
            users.save(u);
        }
        if (pharmacies.count() == 0) {
            seed("City Care Pharmacy", "LIC-001", "0112345678", "Colombo", "Colombo", 6.9271, 79.8612);
            seed("Negombo Health Pharmacy", "LIC-002", "0312222333", "Negombo", "Gampaha", 7.2083, 79.8358);
            seed("Kandy Medi Hub", "LIC-003", "0812223344", "Kandy", "Kandy", 7.2906, 80.6337);
        }
    }

    private void seed(String name, String lic, String phone, String city, String district, double lat, double lng) {
        Address a = new Address();
        a.setStreet("Main Street"); a.setCity(city); a.setDistrict(district); a.setLatitude(lat); a.setLongitude(lng);
        Pharmacy p = new Pharmacy();
        p.setName(name); p.setLicenseNumber(lic); p.setPhone(phone); p.setEmail(lic.toLowerCase() + "@pharmacy.lk");
        p.setAddress(a); p.setVerificationStatus(VerificationStatus.VERIFIED);
        pharmacies.save(p);
    }
}
