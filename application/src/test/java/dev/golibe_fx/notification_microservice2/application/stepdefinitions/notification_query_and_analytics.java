package dev.golibe_fx.notification_microservice2.application.stepdefinitions;
import dev.golibe_fx.notification_microservice2.application.ApplicationTestData;
import dev.golibe_fx.notification_microservice2.application.usecases.NotificationQueryUseCase;
import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import dev.golibe_fx.notification_microservice2.domain.vo.TimeRange;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.when;

/**
 * Step definitions for querying notifications and analytics.
 * Extends ApplicationTestData for shared mocks and sample data.
 */
public class notification_query_and_analytics extends ApplicationTestData {

    @Mock
    private NotificationQueryUseCase queryUseCase;

    private NotificationId queryId;
    private NotificationStatus queryStatus;
    private EventType queryEventType;
    private TimeRange queryTimeRange;

    private Mono<Notification> monoResult;
    private Flux<Notification> fluxResult;
    private Mono<Long> longResult;
    private Mono<Double> doubleResult;
    private Mono<Map<EventType, Long>> mapResult;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        initMocksAndData();
        this.queryTimeRange = TimeRange.of(Instant.now().minusSeconds(3600), Instant.now());
    }

    // ---------------- Given ----------------

//    @Given("a notification exists with ID {string}")
//    public void aNotificationExistsWithID(String id) {
//        queryId = new NotificationId(UUID.fromString(id));
//        when(queryUseCase.findById(queryId)).thenReturn(Mono.just(sampleNotification));
//    }

    @Given("a notification exists with ID {string}")
    public void aNotificationExistsWithID(String id) {
        UUID uuid = UUID.fromString(id);
        queryId = new NotificationId(uuid);

        Notification notifWithId = Notification.receive(
                queryId,
                "TEST-KEY",
                EventType.USER_REGISTERED,
                sampleContent,
                sampleRecipient
        );

        // Set any necessary status if needed
        notifWithId.setStatus(NotificationStatus.SENT);

        // Return this specific notification for the query
        when(queryUseCase.findById(queryId)).thenReturn(Mono.just(notifWithId));
    }


    @Given("the repository contains pending notifications")
    public void repositoryContainsPendingNotifications() {
        fluxResult = Flux.just(sampleNotification);
        when(queryUseCase.getAllPendingNotifications()).thenReturn(fluxResult);
    }

    @Given("the repository contains notifications with status {string}")
    public void repositoryContainsNotificationsWithStatus(String status) {
        queryStatus = NotificationStatus.valueOf(status);

        Notification notif = Notification.receive(
                new NotificationId(UUID.randomUUID()),
                "SAMPLE-KEY",
                EventType.USER_REGISTERED,
                sampleContent,
                sampleRecipient
        );
        notif.setStatus(queryStatus);

        fluxResult = Flux.just(notif);
        when(queryUseCase.findAllByStatus(queryStatus)).thenReturn(fluxResult);

        if (queryStatus == NotificationStatus.SENT) {
            when(queryUseCase.getAllSentNotifications()).thenReturn(fluxResult);
        }
    }

    @Given("the repository contains notifications sent in the last hour")
    public void repositoryContainsNotificationsSentInLastHour() {
        Notification sentNotif = Notification.receive(
                new NotificationId(UUID.randomUUID()),
                "SENT-KEY",
                EventType.USER_REGISTERED,
                sampleContent,
                sampleRecipient
        );
        sentNotif.setStatus(NotificationStatus.SENT);

        fluxResult = Flux.just(sentNotif);
        when(queryUseCase.getAllNotificationsSentWithin(queryTimeRange)).thenReturn(fluxResult);
    }

    @Given("the repository contains notifications of type {string}")
    public void repositoryContainsNotificationsOfType(String type) {
        queryEventType = EventType.valueOf(type);
        longResult = Mono.just(5L);
        doubleResult = Mono.just(0.8);
        when(queryUseCase.countEventByType(queryEventType, queryTimeRange)).thenReturn(longResult);
        when(queryUseCase.getEventConsumptionRate(queryEventType, queryTimeRange)).thenReturn(doubleResult);
    }

    @Given("the repository contains notifications")
    public void repositoryContainsNotifications() {
        mapResult = Mono.just(Map.of(EventType.USER_REGISTERED, 5L));
        when(queryUseCase.getEventFrequency(queryTimeRange)).thenReturn(mapResult);
    }

    // ---------------- When ----------------

    @When("I query the notification by that ID")
    public void iQueryNotificationByID() {
        monoResult = queryUseCase.findById(queryId);
    }

    @When("I query all pending notifications")
    public void iQueryAllPendingNotifications() {
        fluxResult = queryUseCase.getAllPendingNotifications();
    }

    @When("I query notifications by status {string}")
    public void iQueryNotificationsByStatus(String status) {
        fluxResult = queryUseCase.findAllByStatus(NotificationStatus.valueOf(status));
    }

    @When("I query all sent notifications")
    public void iQueryAllSentNotifications() {
        fluxResult = queryUseCase.getAllSentNotifications();
    }

    @When("I query all notifications sent within the last hour")
    public void iQueryAllNotificationsSentWithinLastHour() {
        fluxResult = queryUseCase.getAllNotificationsSentWithin(queryTimeRange);
    }

    @When("I query the count of events by type {string} within the last hour")
    public void iQueryCountOfEventsByTypeWithinLastHour(String type) {
        longResult = queryUseCase.countEventByType(EventType.valueOf(type), queryTimeRange);
    }

    @When("I query the event consumption rate for type {string} within the last hour")
    public void iQueryEventConsumptionRate(String type) {
        doubleResult = queryUseCase.getEventConsumptionRate(EventType.valueOf(type), queryTimeRange);
    }

    @When("I query the event frequency within the last hour")
    public void iQueryEventFrequencyWithinLastHour() {
        mapResult = queryUseCase.getEventFrequency(queryTimeRange);
    }

    // ---------------- Then ----------------

    @Then("I should receive the notification")
    public void iShouldReceiveNotification() {
        StepVerifier.create(monoResult)
                .expectNextMatches(n -> n.getId().equals(queryId))
                .verifyComplete();
    }

    @Then("I should receive the list of pending notifications")
    public void iShouldReceiveListOfPendingNotifications() {
        StepVerifier.create(fluxResult)
                .expectNextCount(1)
                .verifyComplete();
    }

    @Then("I should receive the list of notifications with status {string}")
    public void iShouldReceiveListOfNotificationsWithStatus(String status) {
        StepVerifier.create(fluxResult)
                .expectNextMatches(n -> n.getStatus().name().equals(status))
                .verifyComplete();
    }

    @Then("I should receive the list of sent notifications")
    public void iShouldReceiveListOfSentNotifications() {
        StepVerifier.create(fluxResult)
                .expectNextMatches(n -> n.getStatus() == NotificationStatus.SENT)
                .verifyComplete();
    }

    @Then("I should receive the list of notifications sent within that time range")
    public void iShouldReceiveListOfNotificationsSentWithinThatTimeRange() {
        StepVerifier.create(fluxResult)
                .expectNextMatches(n -> n.getStatus() == NotificationStatus.SENT)
                .verifyComplete();
    }

    @Then("the count should be {string}")
    public void theCountShouldBe(String expected) {
        StepVerifier.create(longResult)
                .expectNext(Long.parseLong(expected))
                .verifyComplete();
    }

    @Then("the consumption rate should be {string}")
    public void theConsumptionRateShouldBe(String expected) {
        StepVerifier.create(doubleResult)
                .expectNext(Double.parseDouble(expected))
                .verifyComplete();
    }

    @Then("the frequency map should contain {string} with count {string}")
    public void theFrequencyMapShouldContain(String type, String count) {
        StepVerifier.create(mapResult)
                .expectNextMatches(map ->
                        map.containsKey(EventType.valueOf(type)) &&
                                map.get(EventType.valueOf(type)).equals(Long.parseLong(count))
                )
                .verifyComplete();
    }
}
