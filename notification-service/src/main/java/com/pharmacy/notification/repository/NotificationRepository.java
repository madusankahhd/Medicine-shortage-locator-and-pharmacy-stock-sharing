package com.pharmacy.notification.repository;
import com.pharmacy.notification.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientTypeAndRecipientIdOrderByCreatedAtDesc(RecipientType type, Long id);
    List<Notification> findByRecipientTypeAndRecipientIdAndReadFalseOrderByCreatedAtDesc(RecipientType type, Long id);
}
