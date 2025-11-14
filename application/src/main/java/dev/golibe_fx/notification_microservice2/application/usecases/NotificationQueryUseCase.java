package dev.golibe_fx.notification_microservice2.application.usecases;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;

import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;

import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import dev.golibe_fx.notification_microservice2.domain.vo.TimeRange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

public interface  NotificationQueryUseCase {

    Mono<Notification> findById(NotificationId id);
    Flux<Notification> findAllByStatus(NotificationStatus status);
    Flux<Notification> getAllPendingNotifications();

    // Analytics use case methods 
    Flux<Notification> getAllSentNotifications();
    Flux<Notification> getAllNotificationsSentWithin(TimeRange timeRange);
    Mono<Long> countEventByType(EventType eventType, TimeRange timeRange);
    Mono<Double> getEventConsumptionRate(EventType eventType, TimeRange timeRange);
    Mono<Map<EventType, Long>> getEventFrequency(TimeRange timeRange);
}
