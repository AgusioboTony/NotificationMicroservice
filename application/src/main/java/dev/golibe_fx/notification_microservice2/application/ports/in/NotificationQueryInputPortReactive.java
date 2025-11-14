package dev.golibe_fx.notification_microservice2.application.ports.in;

import dev.golibe_fx.notification_microservice2.application.ports.out.DomainEventPublisherOutputPort;
import dev.golibe_fx.notification_microservice2.application.ports.out.NotificationRepositoryOutputPort;
import dev.golibe_fx.notification_microservice2.application.ports.out.TimeProvider;
import dev.golibe_fx.notification_microservice2.application.usecases.NotificationQueryUseCase;
import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.service.Implementation.NotificationManagementService;

import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;

import dev.golibe_fx.notification_microservice2.domain.vo.TimeRange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

public class NotificationQueryInputPortReactive implements NotificationQueryUseCase {
    private final NotificationManagementService domainService;
    private final NotificationRepositoryOutputPort repository;
    private final DomainEventPublisherOutputPort eventPublisher;
    private final TimeProvider timeProvider;

    public NotificationQueryInputPortReactive(NotificationManagementService domainService, NotificationRepositoryOutputPort repository, DomainEventPublisherOutputPort eventPublisher, TimeProvider timeProvider) {
        this.domainService = domainService;
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.timeProvider = timeProvider;
    }



    @Override
    public Mono<Notification> findById(NotificationId id) {
        return repository.findById(id);
    }

    @Override
    public Flux<Notification> findAllByStatus(NotificationStatus status) {
        return repository.findAllByStatus(status);
    }


    @Override
    public Flux<Notification> getAllPendingNotifications() {
        return repository.findAllPending(NotificationStatus.PENDING);
    }

    @Override
    public Flux<Notification> getAllSentNotifications() {
        return repository.findAllSent(NotificationStatus.SENT);
    }

    @Override
    public Flux<Notification> getAllNotificationsSentWithin(TimeRange timeRange) {
        return repository.findBySentAtBetween(timeRange);
    }

    @Override
    public Mono<Long> countEventByType(EventType eventType, TimeRange timeRange) {
        return repository.countByEventTypeAndCreatedAtBetween(eventType,timeRange);
    }

    @Override
    public Mono<Double> getEventConsumptionRate(EventType eventType, TimeRange timeRange) {
        Mono<Long> typeCount = repository.countByEventTypeAndCreatedAtBetween(eventType, timeRange);
        Mono<Long> totalCount = repository.countAllByCreatedAtBetween(timeRange);

        return Mono.zip(typeCount, totalCount)
                .map(tuple -> {
                    long typeEvents = tuple.getT1();
                    long totalEvents = tuple.getT2();
                    return totalEvents == 0 ? 0.0 : (double) typeEvents / totalEvents;
                });
    }


    @Override
    public Mono<Map<EventType, Long>> getEventFrequency(TimeRange timeRange) {
        return repository.countEventFrequency(timeRange);
    }

}
