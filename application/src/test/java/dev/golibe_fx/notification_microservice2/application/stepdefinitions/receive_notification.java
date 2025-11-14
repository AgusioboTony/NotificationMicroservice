package dev.golibe_fx.notification_microservice2.application.stepdefinitions;

import dev.golibe_fx.notification_microservice2.application.ApplicationTestData;
import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.vo.Event;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import static org.asynchttpclient.util.Assertions.assertNotNull;

import static org.testng.AssertJUnit.assertEquals;

import java.util.HashMap;
import java.util.Map;

public class receive_notification extends ApplicationTestData {

    private String bodyMessage;
    private String eventKey;
    private EventType eventType;
    private Notification notification; // this is the field that was null before

    @Given("the notification repository is available")
    public void theNotificationRepositoryIsAvailable() {
        initMocksAndData();
        assertNotNull(repository, "Repository should not be null");
    }

    @Given("a unique notification ID {string}")
    public void givenUniqueNotificationId(String id) {
        sampleId = new NotificationId(java.util.UUID.fromString(id));
    }

    @Given("an event type {string}")
    public void givenEventType(String type) {
        this.eventType = EventType.valueOf(type);
    }

    @Given("an event key {string}")
    public void givenEventKey(String key) {
        this.eventKey = key;
    }

    @Given("a body {string}")
    public void givenBody(String body) {
        this.bodyMessage = body;
    }

    @When("I attempt to receive a new notification")
    public void whenIAttemptToReceiveNotification() {
        // Create an Event object
        Event notificationEvent = new Event(
                this.eventType,
                this.eventKey,
                Map.of("message", this.bodyMessage),
                emailSpec,
                phoneSpec,
                pushSpec
        );


        this.notification = notificationManagement.receiveNotification(notificationEvent).block();


        assertNotNull(notification, "Notification should not be null after receiveNotification call");
    }

    @Then("the notification should be received successfully")
    public void thenNotificationShouldBeReceivedSuccessfully() {
        assertNotNull(notification, "Notification should not be null");
        assertEquals(eventKey, notification.getEventKey());
        assertEquals(eventType, notification.getEventType());
    }

    @Then("the repository should contain the new notification")
    public void thenRepositoryShouldContainNewNotification() {
        Notification repoNotification = repository.findById(notification.getId()).block();
        assertNotNull(repoNotification, "Repository should return the notification");
        assertEquals(notification.getId(), repoNotification.getId());
    }
}
