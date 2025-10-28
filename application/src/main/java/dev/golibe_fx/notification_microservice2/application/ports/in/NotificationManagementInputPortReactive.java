package dev.golibe_fx.notification_microservice2.application.ports.in;

import dev.golibe_fx.notification_microservice2.application.ports.out.DomainEventPublisherOutputPort;
import dev.golibe_fx.notification_microservice2.application.ports.out.NotificationRepositoryOutputPort;

import dev.golibe_fx.notification_microservice2.application.ports.out.NotificationSenderOutputPort;
import dev.golibe_fx.notification_microservice2.application.ports.out.TimeProvider;
import dev.golibe_fx.notification_microservice2.application.usecases.NotificationManagementUseCase;
import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationChannel;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.event.DomainEvent;
import dev.golibe_fx.notification_microservice2.domain.event.NotificationSentEvent;
import dev.golibe_fx.notification_microservice2.domain.exception.NotificationNotFoundException;
import dev.golibe_fx.notification_microservice2.domain.service.Implementation.NotificationManagementService;
import dev.golibe_fx.notification_microservice2.domain.vo.Event;
import dev.golibe_fx.notification_microservice2.domain.vo.GatewayResponse;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public class NotificationManagementInputPortReactive implements NotificationManagementUseCase {

    private final NotificationManagementService domainService;
    private final NotificationRepositoryOutputPort repository;
    private final DomainEventPublisherOutputPort eventPublisher;
    private final TimeProvider timeProvider;
    private final Map<NotificationChannel, NotificationSenderOutputPort> senders;

    public NotificationManagementInputPortReactive(
            NotificationManagementService domainService,
            NotificationRepositoryOutputPort repository,
            DomainEventPublisherOutputPort eventPublisher,
            TimeProvider timeProvider,
            Map<NotificationChannel, NotificationSenderOutputPort> senders

    ) {
        this.domainService = domainService;
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.timeProvider = timeProvider;
        this.senders = senders;

    }


    @Override
    public Mono<Notification> receiveNotification(Event event) {
        Notification notification = domainService.receiveNotification(event);
        List<DomainEvent> uncommittedEvents = notification.pullUncommittedEvents();

        return repository.save(notification)
                .doOnSuccess(saved -> {
                    uncommittedEvents.forEach(eventPublisher::publish);
                });
    }

    @Override
    public Mono<Notification> processAndSendNotification(NotificationId id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new NotificationNotFoundException(id)))
                .flatMap(notification -> {
//                    if (!notification.isPending()) {
//                        return Mono.just(notification);
//                    }
                    if (notification.isCancelled()) {
                        return Mono.just(notification);
                    }

                    if (notification.isPending()) {
                        var channel = domainService.determineChannels(notification);
                        //senders acts as a registry or lookup table that maps each channel type to the right implementation.
                        //When you call:you’re saying:“Give me the right sender implementation that knows how to send this notification type
                        NotificationSenderOutputPort sender = senders.get(channel);

                        GatewayResponse response = sender.send(notification);

                        if (response.isSuccess()) {
                            notification.markAsSent(
                                    response.getGatewayName(),
                                    response.getGatewayIp());


                        } else {
                            notification.markAsFailed(timeProvider.now());
                        }

                        notification.recordEvent(new NotificationSentEvent(notification.getId(), timeProvider.now()));

                        return repository.save(notification);
                    }
                    return Mono.just(notification);

                });
    }


    @Override
    public Mono<Notification> findById(NotificationId id) {
        return
                repository.findById(id);
    }


    @Override
    public Flux<Notification> findAllPending() {
        return
                repository.findAllPending(NotificationStatus.PENDING);
    }

    @Override
    public Mono<Notification> registerFailedNotification(NotificationId id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new NotificationNotFoundException(id)))
                .map(notification -> domainService.registerFailedNotification(notification, timeProvider.now()))
                .flatMap(repository::save);
    }

    @Override
    public Mono<Notification> retryNotification(NotificationId id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new NotificationNotFoundException(id)))
                .flatMap(notification -> {
                    if (!notification.isFailed()) {
                        return Mono.just(notification);
                    }

                    Notification retried = domainService.retryNotification(notification);
                    //  retried.recordEvent(new NotificationRetryEvent(retried.getId(), timeProvider.now()));
                    return repository.save(retried)
                            .doOnSuccess(saved ->
                                    saved.pullUncommittedEvents().forEach(eventPublisher::publish)
                            )
                            .flatMap(saved -> processAndSendNotification(saved.getId()));
                });
    }


    @Override
    public Mono<Notification> resetFailureCount(NotificationId id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Notification not found: " + id)))
                .map(domainService::resetFailedNotifications)
                .flatMap(repository::save);
    }

    @Override
    public Mono<Notification> softDelete(NotificationId id, String reason) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Notification not found: " + id)))
                .map(notification -> domainService.softDelete(notification, reason))
                .flatMap(repository::save);
    }

    @Override
    public Mono<Notification> restore(NotificationId id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Notification not found: " + id)))
                .map(domainService::restore)
                .flatMap(repository::save);
    }

    @Override
    public Mono<Void> hardDelete(NotificationId id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Notification not found: " + id)))
                .flatMap(notification -> repository.delete(notification)
                        .then(Mono.fromRunnable(() -> domainService.hardDelete(notification))));
    }

    public Mono<Notification> cancelNotification(NotificationId id, String reason) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new NotificationNotFoundException(id)))
                .flatMap(notification -> {
                    domainService.cancelNotification(notification,reason);
                    return repository.save(notification);
                });
    }

}

