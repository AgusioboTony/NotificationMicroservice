package dev.golibe_fx.notification_microservice2.infrastructure.adapters.output.postgre.repository;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import dev.golibe_fx.notification_microservice2.infrastructure.adapters.output.postgre.entity.NotificationEntityJpa;
import org.springframework.data.jpa.repository.JpaRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

//This is not the main output port, it is a low level output port
public interface JpaNotificationRepository extends JpaRepository<NotificationEntityJpa, UUID> {



    Optional<NotificationEntityJpa> findById(NotificationId id);



    List<NotificationEntityJpa> findAllPending(NotificationStatus status);
}



