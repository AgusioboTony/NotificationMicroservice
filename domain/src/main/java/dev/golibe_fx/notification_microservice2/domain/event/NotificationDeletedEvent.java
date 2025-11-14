package dev.golibe_fx.notification_microservice2.domain.event;

import dev.golibe_fx.notification_microservice2.domain.enums.DomainEventType;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import java.time.Instant;
import java.util.Objects;

public class NotificationDeletedEvent extends AbstractDomainEvent{
    private final NotificationId notificationId;
    private final String reason;
    private final Instant occurredAt;

    public NotificationDeletedEvent(NotificationId notificationId, String reason) {
        this.notificationId = Objects.requireNonNull(notificationId);
        this.reason = Objects.requireNonNull(reason);
        this.occurredAt = Instant.now();
    }

    public NotificationId getNotificationIdId() {
        return notificationId;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }

    @Override
    public DomainEventType eventType() {
        return DomainEventType.USER_DELETED;
    }
}
