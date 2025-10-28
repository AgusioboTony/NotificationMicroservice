package dev.golibe_fx.notification_microservice2.domain.exception;

public class DomainException extends RuntimeException{
    public DomainException(String message) { super(message); }
    public DomainException(String message, Throwable cause) { super(message, cause); }
}
