package com.pharmacy.notification.model;
import jakarta.persistence.*;
import lombok.*;
@Entity @Data @NoArgsConstructor
public class NotificationPreference {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Enumerated(EnumType.STRING) private RecipientType recipientType;
    private Long recipientId;
    private boolean stockRequestAlerts = true;
    private boolean transferAlerts = true;
    private boolean availabilityAlerts = true;
    private boolean stockAlerts = true;

    public boolean allows(NotificationType t) {
        return switch (t) {
            case STOCK_REQUEST -> stockRequestAlerts;
            case TRANSFER_ACCEPTED, TRANSFER_REJECTED, TRANSFER_COMPLETED -> transferAlerts;
            case MEDICINE_AVAILABLE -> availabilityAlerts;
            case LOW_STOCK, OUT_OF_STOCK, EXPIRING_STOCK -> stockAlerts;
            default -> true;
        };
    }
}
