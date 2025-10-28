package dev.golibe_fx.notification_microservice2.domain.event;

import dev.golibe_fx.notification_microservice2.domain.enums.DomainEventType;

import java.time.Instant;

public interface DomainEvent {
    Instant occurredAt();
    DomainEventType eventType();
}
