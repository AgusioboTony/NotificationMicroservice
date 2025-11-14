package dev.golibe_fx.notification_microservice2.domain.event;

import dev.golibe_fx.notification_microservice2.domain.enums.DomainEventType;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import java.time.Instant;
import java.util.Objects;

public class NotificationFailedAttemptsResetEvent extends AbstractDomainEvent{
    private final NotificationId Id;
    private final Instant occurredAt;

    public NotificationFailedAttemptsResetEvent(NotificationId Id) {
        this.Id = Objects.requireNonNull(Id);
        this.occurredAt = Instant.now();
    }

    public NotificationId getNotificationId() {
        return Id;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }

    @Override
    public DomainEventType eventType() {
        return DomainEventType.NOTIFICATION_FAILED_LOGIN_ATTEMPTS_RESET;
    }

}
