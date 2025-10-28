package dev.golibe_fx.notification_microservice2.domain.exception;

import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

public class NotificationAlreadySentException extends DomainException {
    public NotificationAlreadySentException(String notificationId) {
        super("Notification with ID " + notificationId + " has already been sent.");
    }
}
