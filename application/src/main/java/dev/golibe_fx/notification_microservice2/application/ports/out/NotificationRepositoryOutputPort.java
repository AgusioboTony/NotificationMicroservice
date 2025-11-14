package dev.golibe_fx.notification_microservice2.application.ports.out;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;

import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import dev.golibe_fx.notification_microservice2.domain.vo.TimeRange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Reactive Output Port for Notification persistence.
 * Exposes fully reactive repository operations to the application layer.
 */
public interface NotificationRepositoryOutputPort {


    Mono<Notification> save(Notification notification);
    Mono<Notification> findById(NotificationId notificationId);
    Flux<Notification> findAllPending(NotificationStatus status);
    Flux<Notification> findAllByStatus(NotificationStatus status);
    Flux<Notification> findAllSent(NotificationStatus status);
    Mono<Void> delete(Notification notification);

    Flux<Notification> findBySentAtBetween(TimeRange timeRange);

    Mono<Long> countByEventTypeAndCreatedAtBetween(EventType eventType, TimeRange timeRange);
    Mono<Map<EventType, Long>> countEventFrequency(TimeRange timeRange);
    Mono<Long> countAllByCreatedAtBetween(TimeRange timeRange);

}
