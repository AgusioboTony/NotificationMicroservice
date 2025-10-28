package dev.golibe_fx.notification_microservice2.domain.service.Implementation;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationChannel;
import dev.golibe_fx.notification_microservice2.domain.event.NotificationReceivedEvent;
import dev.golibe_fx.notification_microservice2.domain.exception.InvalidNotificationException;
import dev.golibe_fx.notification_microservice2.domain.service.INotificationManagementService;
import dev.golibe_fx.notification_microservice2.domain.specification.EmailFormatSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PhoneNumberSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PushTokenSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.ValidContentSpecification;
import dev.golibe_fx.notification_microservice2.domain.vo.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class NotificationManagementService implements INotificationManagementService {

    private final EmailFormatSpecification emailSpec;
    private final PhoneNumberSpecification phoneSpec;
    private final PushTokenSpecification pushSpec;
    private final ValidContentSpecification contentSpec;

    public NotificationManagementService(
            EmailFormatSpecification emailSpec,
            PhoneNumberSpecification phoneSpec,
            PushTokenSpecification pushSpec,
            ValidContentSpecification contentSpec
    ) {
        this.emailSpec = emailSpec;
        this.phoneSpec = phoneSpec;
        this.pushSpec = pushSpec;
        this.contentSpec = contentSpec;
    }




    public Notification receiveNotification(Event event) {

        if (event == null)
            throw new InvalidNotificationException("Event cannot be null");

        Map<String, Object> body = event.getBody();
        if (body == null || body.isEmpty()) {
            throw new InvalidNotificationException("Notification body is missing");
        }

        String email = Optional.ofNullable(body.get("email")).map(Object::toString).orElse(null);
        String phoneNumber = Optional.ofNullable(body.get("phoneNumber")).map(Object::toString).orElse(null);
        String pushToken = Optional.ofNullable(body.get("pushToken")).map(Object::toString).orElse(null);
        String message = Optional.ofNullable(body.get("message")).map(Object::toString).orElse(null);

        NotificationRecipient recipient = new NotificationRecipient(emailSpec,phoneSpec,pushSpec,email, phoneNumber, pushToken);
        String subject = resolveSubject(event.getEventType());
        String template = resolveTemplate(event.getEventType());

        NotificationContent content = new NotificationContent(contentSpec,subject, template, message);

        Notification notification = Notification.receive(
                NotificationId.generate(),
                event.getEventKey(),
                event.getEventType(),
                content,
                recipient
        );

        notification.recordEvent(new NotificationReceivedEvent(notification.getId(), notification.getReceivedAt()));
        return notification;
    }



    @Override
    public String resolveSubject(EventType eventType) {
        return switch (eventType) {
            case USER_REGISTERED -> "Welcome to GolibeFX!";
            case PASSWORD_RESET -> "Reset Your Password";
            case TRANSACTION_ALERT -> "Transaction Notification";
            case ACCOUNT_VERIFIED -> "Your Account Has Been Verified";
            case DISCIPLESHIP_INVITE -> "You Have Been Invited to Join a Discipleship Group";
            default -> "New Notification from GolibeFX";
        };
    }

    @Override
    public String resolveTemplate(EventType eventType) {
        return switch (eventType) {
            case USER_REGISTERED -> "templates/welcome_email.html";
            case PASSWORD_RESET -> "templates/password_reset.html";
            case TRANSACTION_ALERT -> "templates/transaction_alert.html";
            case ACCOUNT_VERIFIED -> "templates/account_verified.html";
            case DISCIPLESHIP_INVITE -> "templates/discipleship_invite.html";
            default -> "templates/default_notification.html";
        };
    }

    @Override
    public List<NotificationChannel> determineChannels(Notification notification) {
        return switch (notification.getEventType()) {
            case USER_REGISTERED -> List.of(NotificationChannel.EMAIL);
            case PASSWORD_RESET -> List.of(NotificationChannel.EMAIL);
            case TRANSACTION_ALERT -> List.of(NotificationChannel.SMS, NotificationChannel.PUSH);
            case ACCOUNT_VERIFIED -> List.of(NotificationChannel.EMAIL, NotificationChannel.PUSH);
            case DISCIPLESHIP_INVITE -> List.of(NotificationChannel.EMAIL);
            default -> List.of(NotificationChannel.PUSH);
        };
    }

    @Override
    public Notification registerFailedNotification(Notification notification, Instant failedAt) {
        notification.markAsFailed(failedAt);
        return notification;
    }

    @Override
    public Notification retryNotification(Notification notification) {
        if (!notification.isFailed()) {
            return notification;
        }
        notification.retry();
       // notification.recordEvent(new NotificationRetryEvent(notification.getId(), LocalDateTime.now()));
        return notification;
    }
    @Override
    public Notification resetFailedNotifications(Notification notification) {
        notification.resetFailedNotificationAttempts();
        return notification;
    }

    @Override
    public Notification softDelete(Notification notification, String reason) {
        notification.softDelete(reason);
        return notification;
    }

    @Override
    public Notification restore(Notification notification) {
        notification.restoreFromDelete();
        return notification;
    }

    @Override
    public void hardDelete(Notification notification) {
        throw new UnsupportedOperationException("Persistence is handled at the application layer");
    }

    @Override
    public void cancelNotification(Notification notification, String reason) {
        if (!notification.isCancellable()) {
            throw new IllegalStateException("Notification cannot be cancelled");
        }
        notification.cancelNotification(reason);
    }

}
