package dev.golibe_fx.notification_microservice2.domain.event;

import dev.golibe_fx.notification_microservice2.domain.enums.DomainEventType;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import java.time.Instant;
import java.util.Objects;

public class NotificationRestoredEvent extends AbstractDomainEvent{
    private final NotificationId notificationId;
    private final Instant occurredAt;

    public NotificationRestoredEvent(NotificationId notificationId) {
        this.notificationId = Objects.requireNonNull(notificationId);
        this.occurredAt = Instant.now();
    }

    public NotificationId getNotificationIdId() {
        return notificationId;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }

    @Override
    public DomainEventType eventType() {
        return DomainEventType.NOTIFICATION_RESTORED;
    }
}
