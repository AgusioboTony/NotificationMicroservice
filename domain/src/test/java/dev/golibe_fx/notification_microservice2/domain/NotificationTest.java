//package dev.golibe_fx.notification_microservice2.domain;
//
//import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
//import dev.golibe_fx.notification_microservice2.domain.enums.*;
//import dev.golibe_fx.notification_microservice2.domain.event.*;
//import dev.golibe_fx.notification_microservice2.domain.exception.NotificationAlreadySentException;
//import dev.golibe_fx.notification_microservice2.domain.specification.*;
//import dev.golibe_fx.notification_microservice2.domain.vo.*;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//
//import java.time.Instant;
//import java.util.List;
//import java.util.UUID;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//class NotificationTest {
//
//    private NotificationId notificationId;
//    private NotificationContent content;
//    private NotificationRecipient recipient;
//    private ValidContentSpecification contentSpec;
//    private EmailFormatSpecification emailSpec;
//    private PhoneNumberSpecification phoneSpec;
//    private PushTokenSpecification pushSpec;
//
//    @BeforeEach
//    void setUp() {
//
//        contentSpec = new ValidContentSpecification();
//        emailSpec = new EmailFormatSpecification();
//        phoneSpec = new PhoneNumberSpecification();
//        pushSpec = new PushTokenSpecification();
//
//
//        notificationId = new NotificationId(UUID.randomUUID());
//
//
//        content = new NotificationContent(
//                 contentSpec,
//                "Welcome to GolibeFX!",
//                "templates/welcome_email.html",
//                "Hello user, welcome to GolibeFX!"
//        );
//
//
//        recipient = new NotificationRecipient(
//                emailSpec,phoneSpec,pushSpec,
//                "user@example.com",
//                null,
//                null
//        );
//    }
//
//    @Test
//    void shouldReceiveNotificationAndRecordEvent() {
//        Notification notification = Notification.receive(
//                notificationId,
//                "USER_REGISTERED_EVENT",
//                EventType.USER_REGISTERED,
//                content,
//                recipient
//        );
//
//        assertEquals(NotificationStatus.PENDING, notification.getStatus());
//        assertNotNull(notification.getReceivedAt());
//
//        List<DomainEvent> events = notification.pullUncommittedEvents();
//        assertEquals(1, events.size());
//        assertTrue(events.get(0) instanceof NotificationReceivedEvent);
//    }
//
//    @Test
//    void shouldMarkAsSentAndRaiseEvent() {
//        Notification notification = Notification.receive(
//                notificationId, "USER_REGISTERED_EVENT", EventType.USER_REGISTERED, content, recipient
//        );
//
//        notification.markAsSent("Gateway-X", "10.0.0.1");
//
//        assertEquals(NotificationStatus.SENT, notification.getStatus());
//        assertEquals("Gateway-X", notification.getGateway());
//        assertNotNull(notification.getSentAt());
//
//        List<DomainEvent> events = notification.pullUncommittedEvents();
//        assertTrue(events.stream().anyMatch(e -> e instanceof NotificationSentEvent));
//    }
//
//    @Test
//    void shouldThrowExceptionIfAlreadySent() {
//        Notification notification = Notification.receive(
//                notificationId, "USER_REGISTERED_EVENT", EventType.USER_REGISTERED, content, recipient
//        );
//
//        notification.markAsSent("Gateway-X", "10.0.0.1");
//
//        assertThrows(NotificationAlreadySentException.class,
//                () -> notification.markAsSent("Gateway-Y", "10.0.0.2"));
//    }
//
//    @Test
//    void shouldMarkAsFailedAndRecordEvent() {
//        Notification notification = Notification.receive(
//                notificationId, "KEY", EventType.USER_REGISTERED, content, recipient
//        );
//
//        Instant failedAt = Instant.now();
//        notification.markAsFailed(failedAt);
//
//        assertEquals(NotificationStatus.FAILED, notification.getStatus());
//        assertEquals(1, notification.getRetryCount());
//        assertEquals(failedAt, notification.getFailedAt());
//
//        List<DomainEvent> events = notification.pullUncommittedEvents();
//        assertTrue(events.stream().anyMatch(e -> e instanceof NotificationFailedEvent));
//    }
//
//    @Test
//    void shouldCancelNotificationIfNotSent() {
//        Notification notification = Notification.receive(
//                notificationId, "KEY", EventType.USER_REGISTERED, content, recipient
//        );
//
//        notification.cancelNotification("User opted out");
//
//        assertEquals(NotificationStatus.CANCELLED, notification.getStatus());
//        assertEquals("User opted out", notification.getCancelReason());
//        assertNotNull(notification.getCancelledAt());
//    }
//
//    @Test
//    void shouldNotCancelIfAlreadySent() {
//        Notification notification = Notification.receive(
//                notificationId, "KEY", EventType.USER_REGISTERED, content, recipient
//        );
//
//        notification.markAsSent("GatewayX", "10.0.0.1");
//
//        assertThrows(IllegalStateException.class,
//                () -> notification.cancelNotification("Trying to cancel after send"));
//    }
//
//    @Test
//    void shouldRetryFailedNotification() {
//        Notification notification = Notification.receive(
//                notificationId, "KEY", EventType.USER_REGISTERED, content, recipient
//        );
//
//        notification.markAsFailed(Instant.now());
//        Notification retried = notification.retry();
//
//        assertEquals(NotificationStatus.PENDING, retried.getStatus());
//        assertEquals(2, retried.getRetryCount()); // failed -> +1, retry -> +1
//    }
//
//    @Test
//    void retryShouldFailIfNotFailed() {
//        Notification notification = Notification.receive(
//                notificationId, "KEY", EventType.USER_REGISTERED, content, recipient
//        );
//
//        assertThrows(IllegalStateException.class, notification::retry);
//    }
//
//    @Test
//    void shouldSoftDeleteNotificationAndRecordEvent() {
//        Notification notification = Notification.receive(
//                notificationId, "KEY", EventType.USER_REGISTERED, content, recipient
//        );
//
//        notification.softDelete("Expired");
//
//        assertEquals(NotificationStatus.DELETED, notification.getStatus());
//        List<DomainEvent> events = notification.pullUncommittedEvents();
//        assertTrue(events.stream().anyMatch(e -> e instanceof NotificationDeletedEvent));
//    }
//
//    @Test
//    void shouldRestoreDeletedNotificationAndRecordEvent() {
//        Notification notification = Notification.receive(
//                notificationId, "KEY", EventType.USER_REGISTERED, content, recipient
//        );
//
//        notification.softDelete("Expired");
//        notification.pullUncommittedEvents();
//
//        notification.restoreFromDelete();
//
//        assertEquals(NotificationStatus.ACTIVE, notification.getStatus());
//        List<DomainEvent> events = notification.pullUncommittedEvents();
//        assertTrue(events.stream().anyMatch(e -> e instanceof NotificationRestoredEvent));
//    }

//    @Test
//    void shouldResetFailedNotificationAttemptsAndRaiseEvent() {
//        Notification notification = Notification.receive(
//                notificationId, "KEY", EventType.USER_REGISTERED, content, recipient
//        );
//
//        notification.markAsFailed(Instant.now());
//        notification.resetFailedNotificationAttempts();
//
//        List<DomainEvent> events = notification.pullUncommittedEvents();
//        assertTrue(events.stream().anyMatch(e -> e instanceof NotificationFailedAttemptsResetEvent));
//    }
//}
