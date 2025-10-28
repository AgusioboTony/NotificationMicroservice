package dev.golibe_fx.notification_microservice2.domain;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationChannel;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.event.DomainEvent;
import dev.golibe_fx.notification_microservice2.domain.event.NotificationReceivedEvent;
import dev.golibe_fx.notification_microservice2.domain.exception.InvalidNotificationException;
import dev.golibe_fx.notification_microservice2.domain.service.Implementation.NotificationManagementService;
import dev.golibe_fx.notification_microservice2.domain.specification.EmailFormatSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PhoneNumberSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PushTokenSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.ValidContentSpecification;
import dev.golibe_fx.notification_microservice2.domain.vo.Event;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationContent;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationRecipient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**

 * Unit tests for NotificationManagementService
 * verifying domain logic, validation, and event recording.
 */
class NotificationManagementServiceTest {

    @Mock
    private EmailFormatSpecification emailSpec;
    @Mock
    private PhoneNumberSpecification phoneSpec;
    @Mock
    private PushTokenSpecification pushSpec;
    @Mock
    private ValidContentSpecification contentSpec;

    private NotificationManagementService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new NotificationManagementService( emailSpec, phoneSpec,pushSpec, contentSpec);
    }

//    @Test
//    void shouldReceiveNotificationSuccessfully() {
//        // Arrange real specifications for functional validation
//        EmailFormatSpecification emailSpec = new EmailFormatSpecification();
//        PhoneNumberSpecification phoneSpec = new PhoneNumberSpecification();
//        PushTokenSpecification pushSpec = new PushTokenSpecification();
//        ValidContentSpecification contentSpec = new ValidContentSpecification();
//
//
//        // Simulated event payload from an external system
//        Map<String, Object> body = Map.of(
//                "email", "john.doe@example.com",
//                "phoneNumber", "+2348012345678",
//                "pushToken", "samplePushToken123",
//                "message", "Welcome, John!"
//        );
//
//        Event event = new Event(
//                EventType.USER_REGISTERED,
//                "event-key-001",
//                body,
//                emailSpec,
//                phoneSpec,
//                pushSpec
//        );
//
//        NotificationManagementService service =
//                new NotificationManagementService(emailSpec, phoneSpec, pushSpec, contentSpec);
//
//        Notification notification = service.receiveNotification(event);
//
//
//        assertNotNull(notification);
//        assertEquals(NotificationStatus.PENDING, notification.getStatus());
//        assertEquals(EventType.USER_REGISTERED, notification.getEventType());
//        assertEquals("event-key-001", notification.getEventKey());
//
//        NotificationRecipient recipient = notification.getRecipient();
//        NotificationContent content = notification.getContent();
//
//        assertEquals("john.doe@example.com", recipient.getEmail());
//        assertEquals("+2348012345678", recipient.getPhoneNumber());
//        assertEquals("samplePushToken123", recipient.getPushToken());
//
//        assertEquals("Welcome, John!", content.getBody());
//        assertEquals("Welcome to GolibeFX!", content.getSubject());
//        assertEquals("templates/welcome_email.html", content.getTemplate());
//
//        List<DomainEvent> events = notification.pullUncommittedEvents();
//        assertEquals(1, events.size());
//        assertTrue(events.get(0) instanceof NotificationReceivedEvent);
//
//
//    }

    @Test
    void shouldThrowInvalidNotificationExceptionWhenEventIsNull() {
      //  Event event = new Event(EventType.USER_REGISTERED, "key-002", null, emailSpec, phoneSpec, pushSpec);
        assertThrows(InvalidNotificationException.class, () -> service.receiveNotification(null));
    }

    @Test
    void shouldThrowInvalidNotificationExceptionWhenBodyIsMissing() {
        Event event = new Event(EventType.USER_REGISTERED, "key-002", null, emailSpec, phoneSpec, pushSpec);
        assertThrows(InvalidNotificationException.class, () -> service.receiveNotification(event));
    }

    @Test
    void shouldResolveSubjectCorrectly() {
        assertEquals("Welcome to GolibeFX!", service.resolveSubject(EventType.USER_REGISTERED));
        assertEquals("Reset Your Password", service.resolveSubject(EventType.PASSWORD_RESET));
        assertEquals("Your Account Has Been Verified", service.resolveSubject(EventType.ACCOUNT_VERIFIED));
        assertEquals("New Notification from GolibeFX", service.resolveSubject(EventType.UNKNOWN));
    }

    @Test
    void shouldResolveTemplateCorrectly() {
        assertEquals("templates/welcome_email.html", service.resolveTemplate(EventType.USER_REGISTERED));
        assertEquals("templates/password_reset.html", service.resolveTemplate(EventType.PASSWORD_RESET));
        assertEquals("templates/default_notification.html", service.resolveTemplate(EventType.UNKNOWN));
    }

    @Test
    void shouldDetermineCorrectChannelsForDifferentEventTypes() {
        Notification userRegistered = mock(Notification.class);
        when(userRegistered.getEventType()).thenReturn(EventType.USER_REGISTERED);
        assertEquals(List.of(NotificationChannel.EMAIL), service.determineChannels(userRegistered));


        Notification transactionAlert = mock(Notification.class);
        when(transactionAlert.getEventType()).thenReturn(EventType.TRANSACTION_ALERT);
        assertEquals(List.of(NotificationChannel.SMS, NotificationChannel.PUSH), service.determineChannels(transactionAlert));


    }

    @Test
    void shouldRegisterFailedNotification() {
        Notification notification = mock(Notification.class);
        Instant failedAt = Instant.now();

        service.registerFailedNotification(notification, failedAt);
        verify(notification, times(1)).markAsFailed(failedAt);
    }

    @Test
    void shouldRetryNotificationIfFailed() {
        Notification failedNotification = mock(Notification.class);
        when(failedNotification.isFailed()).thenReturn(true);

        service.retryNotification(failedNotification);
        verify(failedNotification, times(1)).retry();
    }

    @Test
    void shouldNotRetryIfNotFailed() {
        Notification notification = mock(Notification.class);
        when(notification.isFailed()).thenReturn(false);

        service.retryNotification(notification);
        verify(notification, never()).retry();
    }


    @Test
    void shouldResetFailedNotifications() {
        Notification notification = mock(Notification.class);
        service.resetFailedNotifications(notification);
        verify(notification, times(1)).resetFailedNotificationAttempts();
    }

    @Test
    void shouldSoftDeleteNotification() {
        Notification notification = mock(Notification.class);
        service.softDelete(notification, "Expired");
        verify(notification, times(1)).softDelete("Expired");
    }

    @Test
    void shouldRestoreNotification() {
        Notification notification = mock(Notification.class);
        service.restore(notification);
        verify(notification, times(1)).restoreFromDelete();
    }

    @Test
    void shouldCancelNotificationIfCancellable() {
        Notification notification = mock(Notification.class);
        when(notification.isCancellable()).thenReturn(true);


        service.cancelNotification(notification, "User opted out");
        verify(notification, times(1)).cancelNotification("User opted out");

    }

    @Test
    void shouldThrowIfNotificationNotCancellable() {
        Notification notification = mock(Notification.class);
        when(notification.isCancellable()).thenReturn(false);


        assertThrows(IllegalStateException.class,
                () -> service.cancelNotification(notification, "Cannot cancel"));

    }
}


