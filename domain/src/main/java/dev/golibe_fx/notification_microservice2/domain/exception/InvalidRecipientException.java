package dev.golibe_fx.notification_microservice2.domain.exception;

public class  InvalidRecipientException extends DomainException {
    public InvalidRecipientException(String reason) {
        super("Invalid notification recipient: " + reason);
    }
}
