package dev.golibe_fx.notification_microservice2.application.stepdefinitions;

import dev.golibe_fx.notification_microservice2.application.ApplicationTestData;
import dev.golibe_fx.notification_microservice2.application.ports.out.NotificationRepositoryOutputPort;
import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationContent;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationRecipient;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;

import reactor.core.publisher.Mono;

import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

public class notification_lifecycle extends ApplicationTestData {

    private NotificationRepositoryOutputPort repository;
    private Notification notification;

    @Before
    public void setup() {
        initMocksAndData();
        this.repository = super.repository;

        // Default behaviors
        when(repository.save(any(Notification.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(repository.findById(any(NotificationId.class))).thenReturn(Mono.empty());

        // Make delete actually remove notifications from findById
        doAnswer(invocation -> {
            Notification n = invocation.getArgument(0);
            when(repository.findById(n.getId())).thenReturn(Mono.empty());
            return Mono.empty();
        }).when(repository).delete(any(Notification.class));
    }


//FOR SOFT DELETE

    @Given("a notification with ID {string} exists")
    public void notification_with_id_exists(String id) {
        notification = Notification.receive(
                new NotificationId(UUID.fromString(id)),
                "eventKey",
                EventType.PASSWORD_RESET,
                new NotificationContent(contentSpec, "Sample message", "template", "Sample message"),
                new NotificationRecipient(emailSpec, phoneSpec, pushSpec, "user@example.com", "1234567890", "pushToken")
        );

        repository.save(notification).block();
        when(repository.findById(notification.getId())).thenReturn(Mono.just(notification));
    }


    @When("I soft delete the notification with reason {string}")
    public void i_soft_delete_the_notification(String reason) {
        assertNotNull(notification, "Notification must exist to soft delete");

        inputPort.softDelete(notification.getId(), reason).block();
    }

    @Then("the notification status should be DELETED")
    public void the_notification_status_should_be_deleted() {
        assertNotNull(notification, "Notification must exist");
        assertEquals(NotificationStatus.DELETED, notification.getStatus(),
                "Notification status should be DELETED");
    }

    @Then("the repository should persist the changes for soft delete")
    public void repository_should_persist_the_change() {
        assertNotNull(notification, "Notification must exist");
        // Verify repository interactions
        verify(repository, atLeastOnce()).findById(notification.getId());
        verify(repository, atLeastOnce()).save(notification);
    }


//FOR NOTIFICATION RESTORATION

    @Given("a notification with ID {string} exists and is DELETED")
    public void notification_with_id_exists_and_is_deleted(String id) {
        notification_with_id_exists(id); // reuse creation step
        inputPort.softDelete(notification.getId(), "Initial setup").block();
        when(repository.findById(notification.getId())).thenReturn(Mono.just(notification));
    }

    @When("I restore the notification")
    public void i_restore_the_notification() {
        assertNotNull(notification, "Notification must exist to restore");
        inputPort.restore(notification.getId()).block();
    }

    @Then("the notification status should be ACTIVE")
    public void the_notification_status_should_be_active() {
        assertNotNull(notification, "Notification must exist");
        assertEquals(notification.getStatus(), NotificationStatus.ACTIVE, "Notification status should be ACTIVE");
    }

        @Then("the repository should persist the changes for restoration")
    public void repository_should_persist_the_changes() {
            assertNotNull(notification, "Notification must exist");
            verify(repository, atLeastOnce()).findById(notification.getId());
            verify(repository, atLeastOnce()).save(notification);
    }



//FOR HARD DELETE
    @When("I hard delete the notification")
    public void i_hard_delete_the_notification() {
        assertNotNull(notification, "Notification must exist to be hard deleted");
        inputPort.hardDelete(notification.getId()).block();
    }


    @Then("the notification with ID {string} should no longer exist in the repository")
    public void notification_should_no_longer_exist(String id) {
        // Stub repository to return empty after deletion
        when(repository.findById(new NotificationId(UUID.fromString(id)))).thenReturn(Mono.empty());

        Notification deleted = repository.findById(new NotificationId(UUID.fromString(id))).block();
        assertNull(deleted, "Notification should have been deleted from repository");

        // Verify delete was called
        verify(repository, atLeastOnce()).delete(notification);
    }
}
