package dev.golibe_fx.notification_microservice2.domain.event;

import dev.golibe_fx.notification_microservice2.domain.enums.DomainEventType;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import java.time.Instant;
import java.util.UUID;

public class NotificationSentEvent extends AbstractDomainEvent {

    private final NotificationId notificationId;

    private final Instant sentAt;

    public NotificationSentEvent(NotificationId notificationId,

                                 Instant sentAt) {

        this.notificationId = notificationId;

        this.sentAt = sentAt;
    }

    public NotificationId getNotificationId() {
        return notificationId;
    }


    public Instant getSentAt() {
        return sentAt;
    }

    @Override
    public DomainEventType eventType() {
        return DomainEventType.NOTIFICATION_SENT_EVENT;
    }
}
