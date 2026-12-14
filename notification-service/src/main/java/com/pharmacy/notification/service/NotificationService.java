package com.pharmacy.notification.service;
import com.pharmacy.notification.dto.Dtos.*;
import com.pharmacy.notification.model.*;
import com.pharmacy.notification.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;

@Service @RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repo;
    private final PreferenceRepository prefs;

    /** Returns empty when the recipient has switched this kind of notification off. */
    public Optional<Notification> create(NotificationRequest r) {
        Optional<NotificationPreference> p = prefs.findByRecipientTypeAndRecipientId(r.recipientType(), r.recipientId());
        if (p.isPresent() && !p.get().allows(r.type())) return Optional.empty();
        Notification n = new Notification();
        n.setRecipientType(r.recipientType()); n.setRecipientId(r.recipientId());
        n.setType(r.type()); n.setTitle(r.title()); n.setMessage(r.message());
        return Optional.of(repo.save(n));
    }

    public List<Notification> all(RecipientType type, Long id) { return repo.findByRecipientTypeAndRecipientIdOrderByCreatedAtDesc(type, id); }
    public List<Notification> unread(RecipientType type, Long id) { return repo.findByRecipientTypeAndRecipientIdAndReadFalseOrderByCreatedAtDesc(type, id); }

    @Transactional
    public Notification markRead(Long id) {
        Notification n = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
        n.setRead(true);
        return repo.save(n);
    }

    public NotificationPreference preferences(RecipientType type, Long id) {
        return prefs.findByRecipientTypeAndRecipientId(type, id).orElseGet(() -> {
            NotificationPreference p = new NotificationPreference();
            p.setRecipientType(type); p.setRecipientId(id);
            return p;
        });
    }

    @Transactional
    public NotificationPreference savePreferences(RecipientType type, Long id, PreferenceRequest r) {
        NotificationPreference p = preferences(type, id);
        if (r.stockRequestAlerts() != null) p.setStockRequestAlerts(r.stockRequestAlerts());
        if (r.transferAlerts() != null) p.setTransferAlerts(r.transferAlerts());
        if (r.availabilityAlerts() != null) p.setAvailabilityAlerts(r.availabilityAlerts());
        if (r.stockAlerts() != null) p.setStockAlerts(r.stockAlerts());
        return prefs.save(p);
    }
}
