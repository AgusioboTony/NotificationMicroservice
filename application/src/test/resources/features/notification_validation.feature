Feature: Validate notification data
  As the notification service
  I want to validate notification fields (email, phone, push token, and message)
  So that only valid notifications are created and processed correctly

  Background:
    Given the notification repository is available

  @validate-create
  Scenario: Validate new notification creation successfully
    When I validate a new notification with:
      | email      | [user@example.com](mailto:user@example.com)      |
      | phone      | +2348012345678        |
      | pushToken  | fcm-1234567890        |
      | message    | Welcome to the app!   |
      | eventType  | USER_REGISTERED       |
      | eventKey   | EVT-001               |
    Then the validation should succeed
    And no exception should be thrown

  @invalid-email
  Scenario: Fail validation when email format is invalid
    When I validate a new notification with email "invalid-email"
    Then the validation should fail
    And I should see an error message containing "Invalid email address"

  @invalid-phone
  Scenario: Fail validation when phone number format is invalid
    When I validate a new notification with phone "1234"
    Then the validation should fail
    And I should see an error message containing "Invalid phone number"

  @missing-push-token
  Scenario: Fail validation when push token is missing for PUSH-related event type
    When I validate a new notification with missing push:
      | pushToken  |                      |
      | eventType  | USER_REGISTERED     |
    Then the validation should fail
    And I should see an error message containing "Push token is required for app notifications"

  @empty-message
  Scenario: Fail validation when message content is empty
    When I validate a new notification with message ""
    Then the validation should fail
    And I should see an error message containing "Message content cannot be empty"



