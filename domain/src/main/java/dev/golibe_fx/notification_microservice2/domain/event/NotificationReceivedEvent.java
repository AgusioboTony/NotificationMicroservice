package dev.golibe_fx.notification_microservice2.domain.event;

import dev.golibe_fx.notification_microservice2.domain.enums.DomainEventType;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import java.time.Instant;

public class NotificationReceivedEvent extends AbstractDomainEvent {

    private final NotificationId id;
    private final Instant receivedAt;

    public NotificationReceivedEvent(

            NotificationId id,
            Instant receivedAt
    ) {

        this.id = id;
        this.receivedAt = receivedAt;
    }



    public NotificationId getId() {
        return id;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    @Override
    public DomainEventType eventType() {
        return DomainEventType.NOTIFICATION_RECEIVED_EVENT;
    }

}
