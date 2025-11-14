@NotificationRepositoryOperations
Feature: Notification Repository Operations
  As an application
  I want to perform repository-related operations on notifications
  So that I can retrieve and manage notifications from persistence

  Background:
    Given a notification repository exists
    And the repository contains the following notifications:
      | id                                   | eventKey | eventType       | content       | subject       | template       | message          | email       | phoneNumber | pushToken | status |
      | 550e8400-e29b-41d4-a716-446655440000 | userCreated | USER_REGISTERED | User created  | Welcome User  | user_template  | Hello User!      | a@b.com    | 1234567890  | token123  | PENDING |
      | 550e8400-e29b-41d4-a716-446655440001 | passwordChanged | PASSWORD_RESET | Password changed | Password Reset | password_template | Your password has been reset | b@c.com | 0987654321 | token456 | SENT |



  Scenario: Find notification by ID
    When I request the notification with id "550e8400-e29b-41d4-a716-446655440000"
    Then the notification should be returned with content "User created" and eventType "USER_REGISTERED"

  Scenario: Fail to find non-existent notification by ID
    When I request the notification with id "550e8400-e29b-41d4-a716-446655440800"
    Then no notification should be returned


  Scenario: Find all notifications by status PENDING
    When I request all notifications with status "PENDING"
    Then the list of notifications should contain 1 notification
    And the eventType of the first notification should be "USER_REGISTERED"


