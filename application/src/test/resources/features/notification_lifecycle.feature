@manage-notifications @lifecycle
Feature: Notification Lifecycle Management
  As an application
  I want to manage the lifecycle of notifications
  So that they can be soft-deleted, restored, or hard-deleted

  Scenario: Soft delete a notification
    Given a notification with ID "123e4567-e89b-12d3-a456-426614174000" exists
    When I soft delete the notification with reason "User requested deletion"
    Then the notification status should be DELETED
    And the repository should persist the changes for soft delete


  Scenario: Restore a previously deleted notification
    Given a notification with ID "123e4567-e89b-12d3-a456-426614174000" exists and is DELETED
    When I restore the notification
    Then the notification status should be ACTIVE
    And the repository should persist the changes for restoration

  Scenario: Hard delete a notification
    Given a notification with ID "123e4567-e89b-12d3-a456-426614174000" exists
    When I hard delete the notification
    Then the notification with ID "123e4567-e89b-12d3-a456-426614174000" should no longer exist in the repository

