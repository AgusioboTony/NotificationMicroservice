package dev.golibe_fx.notification_microservice2.domain.exception;

import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

public class NotificationNotFoundException extends DomainException{

    public NotificationNotFoundException(NotificationId notificationId) {
        super("Notification with ID " + notificationId + " not found.");
    }
}
