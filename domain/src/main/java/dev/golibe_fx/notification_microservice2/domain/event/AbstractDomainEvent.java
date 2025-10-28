package dev.golibe_fx.notification_microservice2.domain.event;

import dev.golibe_fx.notification_microservice2.domain.enums.DomainEventType;

import java.time.Instant;

public abstract class AbstractDomainEvent implements DomainEvent{

    private final Instant occurredAt = Instant.now();
    @Override public Instant occurredAt() { return occurredAt; }

    // force subclasses to provide their type
    @Override
    public abstract DomainEventType eventType();
}
