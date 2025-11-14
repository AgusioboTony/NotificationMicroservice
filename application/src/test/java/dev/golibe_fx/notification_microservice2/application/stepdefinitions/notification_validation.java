package dev.golibe_fx.notification_microservice2.application.stepdefinitions;

import dev.golibe_fx.notification_microservice2.application.ApplicationTestData;
import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.exception.ValidationException;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationContent;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
import dev.golibe_fx.notification_microservice2.domain.vo.NotificationRecipient;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.Before;
import io.cucumber.java.en.*;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.asynchttpclient.util.Assertions.assertNotNull;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

public class notification_validation extends ApplicationTestData {

    private Notification notification;
    private Exception thrownException;

    private static final Pattern EMAIL_REGEX = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.\\w+$");
    private static final Pattern PHONE_REGEX = Pattern.compile("^\\+?\\d{10,15}$");

    @Before
    public void setup() {
        initMocksAndData(); // from ApplicationTestData
    }

    // === Scenario: Validate notification successfully ===
    @When("I validate a new notification with:")
    public void iValidateNewNotificationWith(DataTable dataTable) {
        try {
            Map<String, String> fields = dataTable.asMap(String.class, String.class);

            String email = fields.get("email");
            String phone = fields.get("phone");
            String pushToken = fields.get("pushToken");
            String message = fields.get("message");
            String eventKey = fields.get("eventKey");
            EventType eventType = EventType.valueOf(fields.get("eventType"));

            NotificationRecipient recipient = new NotificationRecipient(

                    emailSpec,phoneSpec,pushSpec,email, phone, pushToken
            );

            NotificationContent content = new NotificationContent(
                    contentSpec,
                    "Notification Title",
                    "template.html",
                    message
            );

            // Validate message content
            if (message == null || message.isBlank()) {
                throw new ValidationException("Message content cannot be empty");
            }

            notification = Notification.receive(
                    new NotificationId(UUID.randomUUID()),
                    eventKey,
                    eventType,
                    content,
                    recipient
            );

            repository.save(notification).block();

        } catch (Exception e) {
            thrownException = e;
        }
    }

    // === Scenario: Invalid Email ===
    @When("I validate a new notification with email {string}")
    public void validateNotificationWithEmail(String email) {
        try {
            String phone = "+2348012345678";
            String pushToken = "fcm-123456";
            String message = "Body message";
            EventType eventType = EventType.USER_REGISTERED;

            validateFields(email, phone, pushToken, message, eventType);

            NotificationRecipient recipient = new NotificationRecipient(

                   emailSpec,phoneSpec,pushSpec, email, phone, pushToken
            );

            NotificationContent content = new NotificationContent(
                    contentSpec,
                    "Title",
                    "template.html",
                    message
            );

            notification = Notification.receive(
                    new NotificationId(UUID.randomUUID()),
                    "EVT-001",
                    eventType,
                    content,
                    recipient
            );

        } catch (Exception e) {
            thrownException = e;
        }
    }

    // === Scenario: Invalid Phone ===
    @When("I validate a new notification with phone {string}")
    public void validateNotificationWithPhone(String phone) {
        try {
            String email = "user@example.com";
            String pushToken = "fcm-123456";
            String message = "Body message";
            EventType eventType = EventType.USER_REGISTERED;

            validateFields(email, phone, pushToken, message, eventType);

            NotificationRecipient recipient = new NotificationRecipient(
                   emailSpec,phoneSpec,pushSpec,email, phone, pushToken
            );

            NotificationContent content = new NotificationContent(
                    contentSpec,
                    "Title",
                    "template.html",
                    message
            );

            notification = Notification.receive(
                    new NotificationId(UUID.randomUUID()),
                    "EVT-002",
                    eventType,
                    content,
                    recipient
            );

        } catch (Exception e) {
            thrownException = e;
        }
    }

    // === Scenario: Missing Push Token ===
    @When("I validate a new notification with missing push:")
    public void validateNotificationWithMissingPushToken(DataTable dataTable) {
        try {
            Map<String, String> fields = dataTable.asMap(String.class, String.class);
            String pushToken = fields.get("pushToken"); // might be blank
            EventType eventType = EventType.valueOf(fields.get("eventType"));
            String email = "user@example.com";
            String phone = "+2348012345678";
            String message = "Push message body";

            validateFields(email, phone, pushToken, message, eventType);

            NotificationRecipient recipient = new NotificationRecipient(

                    emailSpec,phoneSpec,pushSpec,email, phone, pushToken
            );

            NotificationContent content = new NotificationContent(
                    contentSpec,
                    "Push Notification",
                    "template.html",
                    message
            );

            notification = Notification.receive(
                    new NotificationId(UUID.randomUUID()),
                    "EVT-003",
                    eventType,
                    content,
                    recipient
            );

        } catch (Exception e) {
            thrownException = e;
        }
    }

    // === Scenario: Empty Message ===
    @When("I validate a new notification with message {string}")
    public void validateNotificationWithMessage(String message) {
        try {
            String email = "user@example.com";
            String phone = "+2348012345678";
            String pushToken = "fcm-123456";
            EventType eventType = EventType.USER_REGISTERED;

            validateFields(email, phone, pushToken, message, eventType);

            NotificationRecipient recipient = new NotificationRecipient(

                    emailSpec,phoneSpec,pushSpec,email, phone, pushToken
            );

            NotificationContent content = new NotificationContent(
                    contentSpec,
                    "Title",
                    "template.html",
                    message
            );

            notification = Notification.receive(
                    new NotificationId(UUID.randomUUID()),
                    "EVT-004",
                    eventType,
                    content,
                    recipient
            );

        } catch (Exception e) {
            thrownException = e;
        }
    }

    // === Shared validation logic ===
    private void validateFields(String email, String phone, String pushToken, String message, EventType eventType) {
        if (email != null && !EMAIL_REGEX.matcher(email).matches()) {
            throw new ValidationException("Invalid email address");
        }

        if (phone != null && !PHONE_REGEX.matcher(phone).matches()) {
            throw new ValidationException("Invalid phone number");
        }

        if ((pushToken == null || pushToken.isBlank()) && eventType == EventType.USER_REGISTERED) {
            throw new ValidationException("Push token is required for app notifications");
        }

        if (message == null || message.isBlank()) {
            throw new ValidationException("Message content cannot be empty");
        }
    }

    // === Assertions ===
    @Then("the validation should succeed")
    public void validationShouldSucceed() {
        assertNotNull(notification, "Notification should not be null after validation");
        assertNull(thrownException, "No exception should be thrown during validation");
    }

    @Then("no exception should be thrown")
    public void noExceptionShouldBeThrown() {
        assertNull(thrownException, "Unexpected exception occurred: " + thrownException);
    }

    @Then("the validation should fail")
    public void validationShouldFail() {
        assertNotNull(thrownException, "Expected validation to fail, but no exception occurred");
    }

    @Then("I should see an error message containing {string}")
    public void iShouldSeeErrorMessageContaining(String message) {
        assertNotNull(thrownException, "No error was thrown");
        assertTrue(thrownException.getMessage().contains(message),
                "Expected message to contain: " + message + " but got: " + thrownException.getMessage());
    }
}

