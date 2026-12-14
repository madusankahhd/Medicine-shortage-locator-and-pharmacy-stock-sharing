package com.pharmacy.notification.dto;
import com.pharmacy.notification.model.*;
import jakarta.validation.constraints.*;
public final class Dtos {
    private Dtos() {}
    public record NotificationRequest(@NotNull RecipientType recipientType, @NotNull Long recipientId,
                                      @NotNull NotificationType type, @NotBlank String title, @NotBlank String message) {}
    public record PreferenceRequest(Boolean stockRequestAlerts, Boolean transferAlerts,
                                    Boolean availabilityAlerts, Boolean stockAlerts) {}
}
