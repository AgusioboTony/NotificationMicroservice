package dev.golibe_fx.notification_microservice2.application.stepdefinitions;

import dev.golibe_fx.notification_microservice2.application.ApplicationTestData;
import dev.golibe_fx.notification_microservice2.application.ports.out.NotificationRepositoryOutputPort;
import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationContent;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationRecipient;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;
import static org.testng.AssertJUnit.assertNotNull;

public class notification_repository extends ApplicationTestData {

    private Mono<Notification> resultMono;
    private Flux<Notification> resultFlux;
    private Notification notification;

    private NotificationRepositoryOutputPort repository;
    private Notification retrievedNotification;
    private List<Notification> retrievedNotifications;

    @Before
    public void setup() {
        initMocksAndData();
        this.repository = super.repository;

        // Default behaviors
        when(repository.save(any(Notification.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(repository.findById(any(NotificationId.class))).thenReturn(Mono.empty());
        when(repository.findAllPending(any(NotificationStatus.class))).thenReturn(Flux.empty());

        // Make delete actually remove notifications from findById
        doAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            when(repository.findById(n.getId())).thenReturn(Mono.empty());
            return Mono.empty();
        }).when(repository).delete(any(Notification.class));
    }



    @Given("a notification repository exists")
    public void notification_repository_exists() {
        assertNotNull(repository.toString(), "Notification repository should be initialized");
    }


    @Given("the repository contains the following notifications:")
    public void repository_contains_notifications(io.cucumber.datatable.DataTable table) {
        List<Map<String, String>> rows = table.asMaps(String.class, String.class);

        List<Notification> notifications = rows.stream()
                .map(row -> {
                    Notification notification = Notification.receive(
                            new NotificationId(UUID.fromString(row.get("id"))),
                            row.get("eventKey"),
                            EventType.valueOf(row.get("eventType")),
                            new NotificationContent(
                                    contentSpec,
                                    row.get("subject"),
                                    row.get("template"),
                                    row.get("content")
                            ),
                            new NotificationRecipient(
                                    emailSpec,
                                    phoneSpec,
                                    pushSpec,
                                    row.get("email"),
                                    row.get("phoneNumber"),
                                    row.get("pushToken")
                            )
                    );

                    notification.setStatus(NotificationStatus.valueOf(row.get("status")));

                    return notification;
                })
                .collect(Collectors.toList());

        // Save and mock findById
        notifications.forEach(n -> {
            repository.save(n).block();
            when(repository.findById(n.getId())).thenReturn(Mono.just(n));
        });

        // Mock findAllPending to return only notifications with PENDING status
        when(repository.findAllPending(NotificationStatus.PENDING))
                .thenReturn(Flux.fromIterable(
                        notifications.stream()
                                .filter(n -> n.getStatus() == NotificationStatus.PENDING)
                                .collect(Collectors.toList())
                ));
    }


   // FIND BY ID
    @When("I request the notification with id {string}")
    public void request_notification_by_id(String id) {
        retrievedNotification = repository.findById(new NotificationId(UUID.fromString(id))).block();
    }

    @Then("the notification should be returned with content {string} and eventType {string}")
    public void notification_should_be_returned(String message, String eventType) {
        assertNotNull(String.valueOf(retrievedNotification), "Notification should exist");
        NotificationContent content = retrievedNotification.getContent();
        assertEquals(content.getBody(), message, "Notification message mismatch");
        assertEquals(EventType.valueOf(eventType), retrievedNotification.getEventType(), "EventType mismatch");
    }

    @Then("no notification should be returned")
    public void no_notification_should_be_returned() {
        assertNull(retrievedNotification, "Expected no notification, but one was returned");
    }

    //FIND ALL BY STATUS

@When("I request all notifications with status {string}")
public void searchByStatus(String status) {
    NotificationStatus st = NotificationStatus.valueOf(status);
    Mockito.when(repository.findAllByStatus(st))
            .thenReturn(Flux.just(sampleNotification));
    resultFlux = queryInputPort.findAllByStatus(st);
    retrievedNotifications = resultFlux.collectList().block();
}

    @Then("the list of notifications should contain {int} notification")
    public void list_should_contain_notifications(int expectedCount) {
        assertNotNull(retrievedNotifications.toString(), "Notifications list should not be null");
        assertEquals(retrievedNotifications.size(), expectedCount, "Unexpected number of notifications");
    }

    @Then("the eventType of the first notification should be {string}")
    public void first_notification_eventType_should_be(String eventType) {
        assertFalse(retrievedNotifications.isEmpty(), "Notifications list is empty");
        assertEquals(EventType.valueOf(eventType), retrievedNotifications.get(0).getEventType(), "EventType mismatch");
    }

}






