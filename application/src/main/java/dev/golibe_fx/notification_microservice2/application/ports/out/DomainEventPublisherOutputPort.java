package dev.golibe_fx.notification_microservice2.application.ports.out;

import dev.golibe_fx.notification_microservice2.domain.event.DomainEvent;

public interface DomainEventPublisherOutputPort {
    void publish(DomainEvent event);
}
