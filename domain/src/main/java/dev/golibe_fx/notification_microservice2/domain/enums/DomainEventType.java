package dev.golibe_fx.notification_microservice2.domain.enums;

public enum DomainEventType {
    NOTIFICATION_RECEIVED_EVENT,
    NOTIFICATION_SENT_EVENT,
    NOTIFICATION_FAILED_EVENT,
    NOTIFICATION_FAILED_LOGIN_ATTEMPTS_RESET,
    NOTIFICATION_RESTORED,
    USER_DELETED
}
