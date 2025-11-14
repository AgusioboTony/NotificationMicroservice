@manage-notifications
@receive-notification
Feature: Receive Notification
  As an application
  I want to receive notifications based on incoming events
  So that I can store them in the repository

  Background:
    Given the notification repository is available

  Scenario: Successfully receive a new notification
    Given a unique notification ID "123e4567-e89b-12d3-a456-426614174000"
    And an event type "USER_REGISTERED"
    And an event key "USER-20251016-001"
    And a body "New user John registered successfully"
    When I attempt to receive a new notification
    Then the notification should be received successfully
    And the repository should contain the new notification

