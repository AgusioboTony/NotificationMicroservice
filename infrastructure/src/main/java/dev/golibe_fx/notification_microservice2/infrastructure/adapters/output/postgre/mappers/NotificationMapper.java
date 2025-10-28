package dev.golibe_fx.notification_microservice2.infrastructure.adapters.output.postgre.mappers;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationContent;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationRecipient;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import dev.golibe_fx.notification_microservice2.domain.specification.ValidContentSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.EmailFormatSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PhoneNumberSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PushTokenSpecification;
import dev.golibe_fx.notification_microservice2.infrastructure.adapters.output.postgre.entity.NotificationEntityJpa;

import java.util.Objects;

public class NotificationMapper {

    private static final ValidContentSpecification contentSpec = new ValidContentSpecification();
    private static final EmailFormatSpecification emailSpec = new EmailFormatSpecification();
    private static final PhoneNumberSpecification phoneSpec = new PhoneNumberSpecification();
    private static final PushTokenSpecification pushSpec = new PushTokenSpecification();

    // =========================================
    // Domain → Entity
    // =========================================
    public static NotificationEntityJpa toJpaEntity(Notification domain) {
        if (domain == null) return null;

        NotificationEntityJpa entity = new NotificationEntityJpa();
        entity.setId(domain.getId().getValue());
        entity.setEventKey(domain.getEventKey());
        entity.setEventType(domain.getEventType());

        // Flattened VOs
        entity.setContentBody(domain.getContent().getBody());

        // Pick one recipient channel in priority order: push > email > phone
        String recipient = domain.getRecipient().getPushToken();
        if (recipient == null || recipient.isEmpty()) {
            recipient = domain.getRecipient().getEmail();
        }
        if (recipient == null || recipient.isEmpty()) {
            recipient = domain.getRecipient().getPhoneNumber();
        }
        entity.setRecipient(Objects.requireNonNull(recipient, "At least one recipient must be provided"));

        entity.setStatus(domain.getStatus());
        entity.setGateway(domain.getGateway());
        entity.setGatewayIp(domain.getGatewayIp());
        entity.setLastAttemptAt(domain.getLastAttemptAt());
        entity.setReceivedAt(domain.getReceivedAt());
        entity.setSentAt(domain.getSentAt());
        entity.setFailedAt(domain.getFailedAt());
        entity.setRetryCount(domain.getRetryCount());
        entity.setMaxRetries(domain.getMaxRetries());

        return entity;
    }

    // =========================================
    // Entity → Domain
    // =========================================
    public static Notification toDomain(NotificationEntityJpa entity) {
        if (entity == null) return null;

        // Rehydrate content VO using body only (subject/template can be null or default)
        NotificationContent content = new NotificationContent(
                 contentSpec,
                "",          // subject placeholder
                "",          // template placeholder
                entity.getContentBody()
        );

        // Rehydrate recipient VO using stored recipient as email, phone, or push
        String storedRecipient = entity.getRecipient();
        NotificationRecipient recipient;
        if (emailSpec.isSatisfiedBy(storedRecipient)) {
            recipient = new NotificationRecipient(emailSpec,phoneSpec,pushSpec, storedRecipient, null, null);
        } else if (phoneSpec.isSatisfiedBy(storedRecipient)) {
            recipient = new NotificationRecipient( emailSpec,phoneSpec,pushSpec,null, storedRecipient, null);
        } else {
            recipient = new NotificationRecipient( emailSpec,phoneSpec,pushSpec,null, null, storedRecipient);
        }

        return Notification.rehydrate(
                new NotificationId(entity.getId()),
                entity.getEventKey(),
                entity.getEventType(),
                content,
                recipient,
                entity.getStatus(),
                entity.getLastAttemptAt(),
                entity.getGateway(),
                entity.getGatewayIp(),
                entity.getReceivedAt(),
                entity.getSentAt(),
                entity.getFailedAt(),
                entity.getRetryCount(),
                entity.getMaxRetries()

        );
    }
}
