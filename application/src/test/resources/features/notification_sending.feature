#@manage-notifications
#@send-notification
#Feature: Notification Sending, Retry & Cancellation
#  As an application
#  I want to send, retry, and cancel notifications
#  So that delivery and retries are tracked
#
#  Background:
#    Given the notificationn repository is available
#
#  Scenario: Proceed and send a pending notification
#    Given a pending notification with ID "notif-001"
#    When I proceed and send the notification
#    Then the notification status should be updated to "SENT"
#    And a domain event "NotificationSentEvent" should be recorded

#  Scenario Outline: Retry a failed notification
#    Given a notification with status "FAILED" and retry count <current_retry> and retry limit <limit>
#    When I retry the notification
#    Then the retry count should be updated to <expected_retry>
#    And <send_attempt> send attempt should be triggered
#
#    Examples:
#      | current_retry | limit | expected_retry | send_attempt |
#      | 0             | 3     | 1              | a new        |
#      | 1             | 3     | 2              | a new        |
#      | 3             | 3     | 3              | no           |
#
#  Scenario: Cancel a pending notification
#    Given a notification with status "PENDING"
#    When I cancel the notification
#    Then the notification status should be updated to "CANCELLED"
#    And no further delivery should occur

