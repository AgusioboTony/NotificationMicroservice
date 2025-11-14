//package dev.golibe_fx.notification_microservice2.application.stepdefinitions;
//
//import dev.golibe_fx.notification_microservice2.application.ApplicationTestData;
//import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
//import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
//import dev.golibe_fx.notification_microservice2.domain.event.NotificationSentEvent;
//import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
//import io.cucumber.java.Before;
//import io.cucumber.java.en.*;
//import reactor.core.publisher.Mono;
//import reactor.test.StepVerifier;
//
//import java.util.UUID;
//
//import static org.mockito.Mockito.*;
//
//public class notification_sending extends ApplicationTestData {
//
//    private Notification currentNotification;
//
//    @Before
//    public void setup() {
//        // Initialize all mocks, sender map, sample data, and input port
//        initMocksAndData();
//    }
//
//    // ----------------- Background -----------------
//    @Given("the notificationn repository is available")
//    public void notificationRepositoryIsAvailable() {
//        assert repository != null;
//    }
//
//    // ----------------- Send pending notification -----------------
//    @Given("a pending notification with ID {string}")
//    public void pendingNotificationWithId(String id) {
//        currentNotification = Notification.receive(
//                new NotificationId(UUID.randomUUID()),
//                "SAMPLE-KEY",
//                sampleNotification.getEventType(),
//                sampleContent,
//                sampleRecipient
//        );
//        currentNotification.setStatus(NotificationStatus.PENDING);
//
//        // Mock repository findById for this notification
//        mockFindById(currentNotification.getId(), currentNotification);
//    }
//
//    @When("I proceed and send the notification")
//    public void proceedAndSendNotification() {
//        Mono<Notification> result = inputPort.processAndSendNotification(currentNotification.getId());
//
//        StepVerifier.create(result)
//                .expectNextMatches(notif -> {
//                    // Notification status should be SENT
//                    return notif.getStatus() == NotificationStatus.SENT;
//                })
//                .verifyComplete();
//
//        // Verify that a domain event was published
//        verify(eventPublisher, atLeastOnce()).publish(any(NotificationSentEvent.class));
//    }
//
//    @Then("the notification status should be updated to {string}")
//    public void notificationStatusShouldBe(String status) {
//        NotificationStatus expectedStatus = NotificationStatus.valueOf(status);
//        assert currentNotification.getStatus() == expectedStatus;
//    }
//
//    @Then("a domain event {string} should be recorded")
//    public void domainEventShouldBeRecorded(String eventName) {
//        // Ensure NotificationSentEvent was published
//        verify(eventPublisher).publish(any(NotificationSentEvent.class));
//    }
//}


//    // ------------------- Retry failed notification -------------------
//    @Given("a notification with status {string} and retry count {int} and retry limit {int}")
//    public void failedNotificationWithRetry(String status, int currentRetry, int limit) {
//        currentNotification = Notification.receive(
//                new NotificationId(UUID.randomUUID()),
//                "SAMPLE-KEY",
//                sampleNotification.getEventType(),
//                sampleContent,
//                sampleRecipient
//        );
//        currentNotification.setStatus(NotificationStatus.valueOf(status));
//        currentNotification.setRetryCount(currentRetry);
//        currentNotification.setRetryLimit(limit);
//        mockFindById(currentNotification.getId(), currentNotification);
//    }
//
//    @When("I retry the notification")
//    public void retryNotification() {
//        Mono<Notification> result = inputPort.retryNotification(currentNotification.getId());
//        StepVerifier.create(result)
//                .expectNextMatches(notif -> {
//                    sendAttempted = notif.getRetryCount() > currentNotification.getRetryCount();
//                    return true;
//                })
//                .verifyComplete();
//    }
//
//    @Then("the retry count should be updated to {int}")
//    public void retryCountShouldBeUpdated(int expectedRetry) {
//        assert currentNotification.getRetryCount() == expectedRetry;
//    }
//
//    @Then("{word} send attempt should be triggered")
//    public void sendAttemptShouldBeTriggered(String sendAttempt) {
//        if (sendAttempt.equalsIgnoreCase("no")) {
//            assert !sendAttempted;
//        } else {
//            assert sendAttempted;
//        }
//    }
//
//    // ------------------- Cancel notification -------------------
//    @Given("a notification with status {string}")
//    public void notificationWithStatus(String status) {
//        currentNotification = Notification.receive(
//                new NotificationId(UUID.randomUUID()),
//                "SAMPLE-KEY",
//                sampleNotification.getEventType(),
//                sampleContent,
//                sampleRecipient
//        );
//        currentNotification.setStatus(NotificationStatus.valueOf(status));
//        mockFindById(currentNotification.getId(), currentNotification);
//    }
//
//    @When("I cancel the notification")
//    public void cancelNotification() {
//        Mono<Notification> result = inputPort.cancelNotification(currentNotification.getId());
//        StepVerifier.create(result)
//                .expectNextMatches(notif -> notif.getStatus() == NotificationStatus.CANCELLED)
//                .verifyComplete();
//    }
//
//    @Then("no further delivery should occur")
//    public void noFurtherDeliveryShouldOccur() {
//        assert currentNotification.getStatus() == NotificationStatus.CANCELLED;
//    }
//}
