package com.pharmacy.notification.model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
@Entity @Data @NoArgsConstructor
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Enumerated(EnumType.STRING) private RecipientType recipientType;
    private Long recipientId;
    @Enumerated(EnumType.STRING) private NotificationType type;
    private String title;
    @Column(length = 500) private String message;
    @Column(name = "is_read") private boolean read;
    private LocalDateTime createdAt = LocalDateTime.now();
}
