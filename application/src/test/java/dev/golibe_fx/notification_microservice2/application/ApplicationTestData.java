
package dev.golibe_fx.notification_microservice2.application;

import dev.golibe_fx.notification_microservice2.application.ports.in.NotificationManagementInputPortReactive;
import dev.golibe_fx.notification_microservice2.application.ports.in.NotificationQueryInputPortReactive;
import dev.golibe_fx.notification_microservice2.application.ports.out.*;
import dev.golibe_fx.notification_microservice2.application.usecases.NotificationManagementUseCase;
import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationChannel;
import dev.golibe_fx.notification_microservice2.domain.service.Implementation.NotificationManagementService;
import dev.golibe_fx.notification_microservice2.domain.specification.*;
import dev.golibe_fx.notification_microservice2.domain.vo.*;
import org.mockito.Mockito;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public abstract class ApplicationTestData {

    // ----------------- Mocked Specifications -----------------
    protected EmailFormatSpecification emailSpec;
    protected PhoneNumberSpecification phoneSpec;
    protected PushTokenSpecification pushSpec;
    protected ValidContentSpecification contentSpec;

    // ----------------- Mocked Dependencies -----------------
    protected NotificationRepositoryOutputPort repository;
    protected DomainEventPublisherOutputPort eventPublisher;
    protected TimeProvider timeProvider;

    // ----------------- Domain Service -----------------
    protected NotificationManagementService domainService;

    // ----------------- Sender Map -----------------
    protected Map<NotificationChannel, NotificationSenderOutputPort> senders;

    // ----------------- Application Input Ports -----------------
    protected NotificationManagementInputPortReactive inputPort;
    protected NotificationQueryInputPortReactive queryInputPort;

    // ----------------- Sample Data -----------------
    protected NotificationId sampleId;
    protected NotificationContent sampleContent;
    protected Notification sampleNotification;
    protected NotificationRecipient sampleRecipient;
    protected NotificationManagementUseCase notificationManagement;



    protected void initMocksAndData() {
        // Initialize sender map before using
        senders = new HashMap<>();

        // ----------------- Specifications -----------------
        emailSpec = mock(EmailFormatSpecification.class);
        phoneSpec = mock(PhoneNumberSpecification.class);
        pushSpec = mock(PushTokenSpecification.class);
        contentSpec = mock(ValidContentSpecification.class);
        sampleRecipient = mock(NotificationRecipient.class);

        when(emailSpec.isSatisfiedBy(any())).thenReturn(true);
        when(phoneSpec.isSatisfiedBy(any())).thenReturn(true);
        when(pushSpec.isSatisfiedBy(any())).thenReturn(true);
        when(contentSpec.isSatisfiedBy(any())).thenReturn(true);

        // ----------------- Dependencies -----------------
        repository = mock(NotificationRepositoryOutputPort.class);
        eventPublisher = mock(DomainEventPublisherOutputPort.class);
        timeProvider = mock(TimeProvider.class);

        // ----------------- Sender Map -----------------
        NotificationSenderOutputPort emailSender = mock(NotificationSenderOutputPort.class);
        NotificationSenderOutputPort smsSender = mock(NotificationSenderOutputPort.class);
        NotificationSenderOutputPort pushSender = mock(NotificationSenderOutputPort.class);

        senders.put(NotificationChannel.EMAIL, emailSender);
        senders.put(NotificationChannel.SMS, smsSender);
        senders.put(NotificationChannel.PUSH, pushSender);

        // Stub sender.send(...) to return notification as success
        senders.values().forEach(sender ->
                when(sender.send(any(Notification.class)))
                        .thenAnswer(inv -> Mono.just(inv.getArgument(0)))
        );

        // ----------------- Domain Service -----------------
        domainService = new NotificationManagementService(emailSpec, phoneSpec, pushSpec, contentSpec);

        // ----------------- Input Ports -----------------
        inputPort = new NotificationManagementInputPortReactive(domainService, repository, eventPublisher, timeProvider, senders);
        queryInputPort = new NotificationQueryInputPortReactive(domainService, repository, eventPublisher, timeProvider);

        // ----------------- Sample Data -----------------
        sampleId = new NotificationId(UUID.randomUUID());
        sampleContent = new NotificationContent(
                contentSpec,
                "Welcome to Golibe Fx",
                "User_Registered.html",
                "Sample message content"
        );

        sampleNotification = Notification.receive(
                sampleId,
                "SAMPLE-KEY",
                EventType.USER_REGISTERED,
                sampleContent,
                sampleRecipient
        );

        // ----------------- NotificationManagementUseCase Mock -----------------
        notificationManagement = mock(NotificationManagementUseCase.class);

        // Stub receiveNotification to return a valid notification
        when(notificationManagement.receiveNotification(any(Event.class)))
                .thenAnswer(invocation -> {
                    Event event = invocation.getArgument(0);

                    Notification notif = Notification.receive(
                            new NotificationId(UUID.fromString("123e4567-e89b-12d3-a456-426614174000")),
                            event.getEventKey(),
                            event.getEventType(),
                            new NotificationContent(contentSpec, "Welcome to Golibe Fx", "template.html", (String) event.getBody().get("message")),
                            sampleRecipient
                    );

                    // Also stub repository to return this notification
                    when(repository.findById(notif.getId())).thenReturn(Mono.just(notif));

                    return Mono.just(notif);
                });

        // ----------------- Repository Mocks -----------------
        // Save returns same notification
        when(repository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification notif = inv.getArgument(0);
            when(repository.findById(notif.getId())).thenReturn(Mono.just(notif));
            return Mono.just(notif);
        });

        // Default findById for sampleNotification
        when(repository.findById(sampleId)).thenReturn(Mono.just(sampleNotification));
    }


}
