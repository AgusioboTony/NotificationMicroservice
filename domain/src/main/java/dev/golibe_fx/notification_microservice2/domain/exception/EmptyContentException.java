package dev.golibe_fx.notification_microservice2.domain.exception;

public class EmptyContentException extends DomainException {
    public EmptyContentException() {
        super("Notification content cannot be empty.");
    }
}
