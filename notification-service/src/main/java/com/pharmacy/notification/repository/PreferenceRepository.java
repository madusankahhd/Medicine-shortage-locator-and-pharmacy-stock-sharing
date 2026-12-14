package com.pharmacy.notification.repository;
import com.pharmacy.notification.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface PreferenceRepository extends JpaRepository<NotificationPreference, Long> {
    Optional<NotificationPreference> findByRecipientTypeAndRecipientId(RecipientType type, Long id);
}
