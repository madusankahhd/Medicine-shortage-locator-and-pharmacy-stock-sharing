package com.pharmacy.userpharmacy.controller;
import com.pharmacy.userpharmacy.dto.Dtos.*;
import com.pharmacy.userpharmacy.model.*;
import com.pharmacy.userpharmacy.repository.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.UUID;

@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    /** Demo login: returns an opaque token. Replace with JWT for production use. */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest r) {
        User u = users.findByEmail(r.email())
            .filter(x -> x.isActive() && encoder.matches(r.password(), x.getPasswordHash()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return new LoginResponse(UUID.randomUUID().toString(), u.getId(), u.getFullName(), u.getRole().getName(), u.getPharmacyId());
    }

    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public User register(@Valid @RequestBody RegisterRequest r) {
        String roleName = r.roleName() == null ? "USER" : r.roleName().toUpperCase();
        if (roleName.equals("ADMIN")) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin accounts cannot be self-registered");
        if (users.findByEmail(r.email()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        Role role = roles.findByName(roleName).orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown role: " + roleName));
        User u = new User();
        u.setFullName(r.fullName()); u.setEmail(r.email()); u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(role); u.setPharmacyId(r.pharmacyId());
        return users.save(u);
    }
}
