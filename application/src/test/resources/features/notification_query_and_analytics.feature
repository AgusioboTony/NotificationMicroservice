@query-notifications
Feature: Query Notifications
  As an application
  I want to query notifications
  So that I can retrieve them by ID, status, pending, sent, or analytics

  # ---------------- Find by ID ----------------
  Scenario: Find notification by ID
    Given a notification exists with ID "123e4567-e89b-12d3-a456-426614174000"
    When I query the notification by that ID
    Then I should receive the notification

  # ---------------- Get all pending ----------------
  Scenario: Get all pending notifications
    Given the repository contains pending notifications
    When I query all pending notifications
    Then I should receive the list of pending notifications

  # ---------------- Find by status ----------------
  Scenario: Find all notifications by status
    Given the repository contains notifications with status "SENT"
    When I query notifications by status "SENT"
    Then I should receive the list of notifications with status "SENT"

  # ---------------- Get all sent ----------------
  Scenario: Get all sent notifications
    Given the repository contains notifications with status "SENT"
    When I query all sent notifications
    Then I should receive the list of sent notifications

  # ---------------- Get notifications sent within time range ----------------
  Scenario: Get all notifications sent within a time range
    Given the repository contains notifications sent in the last hour
    When I query all notifications sent within the last hour
    Then I should receive the list of notifications sent within that time range

  # ---------------- Count events by type ----------------
  Scenario: Count events by type within a time range
    Given the repository contains notifications of type "USER_REGISTERED"
    When I query the count of events by type "USER_REGISTERED" within the last hour
    Then the count should be "5"

  # ---------------- Event consumption rate ----------------
  Scenario: Get event consumption rate
    Given the repository contains notifications of type "USER_REGISTERED"
    When I query the event consumption rate for type "USER_REGISTERED" within the last hour
    Then the consumption rate should be "0.8"

  # ---------------- Event frequency map ----------------
  Scenario: Get event frequency map
    Given the repository contains notifications
    When I query the event frequency within the last hour
    Then the frequency map should contain "USER_REGISTERED" with count "5"
