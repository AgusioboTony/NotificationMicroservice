package dev.golibe_fx.notification_microservice2.domain.event;

import dev.golibe_fx.notification_microservice2.domain.enums.DomainEventType;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import java.util.UUID;

public class NotificationFailedEvent extends AbstractDomainEvent {

    private final NotificationId notificationId;

    private final int retryCount;

    public NotificationFailedEvent(NotificationId notificationId, int retryCount) {
        this.notificationId = notificationId;

        this.retryCount = retryCount;
    }

    public NotificationId getNotificationId() { return notificationId; }

    public int getRetryCount() { return retryCount; }

    @Override
    public DomainEventType eventType() {
        return DomainEventType.NOTIFICATION_FAILED_EVENT;
    }
}

