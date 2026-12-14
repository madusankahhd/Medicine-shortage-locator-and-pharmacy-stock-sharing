package com.pharmacy.notification.controller;
import com.pharmacy.notification.dto.Dtos.*;
import com.pharmacy.notification.model.*;
import com.pharmacy.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/notifications") @RequiredArgsConstructor
public class NotificationController {
    private final NotificationService service;

    /** 201 when stored, 202 when the recipient has disabled this notification type. */
    @PostMapping
    public ResponseEntity<Notification> create(@Valid @RequestBody NotificationRequest r) {
        return service.create(r).map(n -> ResponseEntity.status(201).body(n)).orElseGet(() -> ResponseEntity.accepted().build());
    }

    @GetMapping("/user/{userId}")
    public List<Notification> forUser(@PathVariable Long userId) { return service.all(RecipientType.USER, userId); }

    @GetMapping("/pharmacy/{pharmacyId}")
    public List<Notification> forPharmacy(@PathVariable Long pharmacyId) { return service.all(RecipientType.PHARMACY, pharmacyId); }

    @GetMapping("/unread/{userId}")
    public List<Notification> unreadForUser(@PathVariable Long userId) { return service.unread(RecipientType.USER, userId); }

    @GetMapping("/unread/pharmacy/{pharmacyId}")
    public List<Notification> unreadForPharmacy(@PathVariable Long pharmacyId) { return service.unread(RecipientType.PHARMACY, pharmacyId); }

    @PutMapping("/{id}/read")
    public Notification markRead(@PathVariable Long id) { return service.markRead(id); }

    @GetMapping("/preferences/{type}/{id}")
    public NotificationPreference preferences(@PathVariable RecipientType type, @PathVariable Long id) { return service.preferences(type, id); }

    @PutMapping("/preferences/{type}/{id}")
    public NotificationPreference savePreferences(@PathVariable RecipientType type, @PathVariable Long id, @RequestBody PreferenceRequest r) {
        return service.savePreferences(type, id, r);
    }
}
