package dev.golibe_fx.notification_microservice2.application.ports.out;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Reactive Output Port for Notification persistence.
 * Exposes fully reactive repository operations to the application layer.
 */
public interface NotificationRepositoryOutputPort {


    Mono<Notification> save(Notification notification);


    Mono<Notification> findById(NotificationId id);


    Flux<Notification> findAllPending(NotificationStatus status);

    Mono<Void> delete(Notification notification);
}
