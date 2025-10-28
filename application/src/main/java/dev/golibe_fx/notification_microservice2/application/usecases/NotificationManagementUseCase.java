package dev.golibe_fx.notification_microservice2.application.usecases;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.vo.Event;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface NotificationManagementUseCase {

    Mono<Notification> receiveNotification(Event event);

    Mono<Notification> findById(NotificationId id);
    Flux<Notification> findAllPending();

    Mono<Notification> processAndSendNotification(NotificationId id);


    Mono<Notification> registerFailedNotification(NotificationId id);
    Mono<Notification> retryNotification(NotificationId id);
    Mono<Notification> resetFailureCount(NotificationId id);

    Mono<Notification> cancelNotification(NotificationId id, String reason);
    Mono<Notification> softDelete(NotificationId id, String reason);
    Mono<Notification> restore(NotificationId id);
    Mono<Void> hardDelete(NotificationId id);
}
