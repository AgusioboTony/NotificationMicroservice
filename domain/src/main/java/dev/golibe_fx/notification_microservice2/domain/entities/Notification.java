package dev.golibe_fx.notification_microservice2.domain.entities;

import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationChannel;
import dev.golibe_fx.notification_microservice2.domain.event.*;
import dev.golibe_fx.notification_microservice2.domain.exception.NotificationAlreadySentException;
import dev.golibe_fx.notification_microservice2.domain.vo.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Notification {

    private final NotificationId id;
    private final String eventKey;
    private final EventType eventType;
    private final NotificationContent content;
    private final NotificationRecipient recipient;
    private NotificationStatus status;
    private Instant receivedAt;
    private Instant sentAt;
    private Instant cancelledAt;
    private Instant failedAt;
    private String cancelReason;
    private String gateway;
    private String gatewayIp;
    private int retryCount;
    private int maxRetries = 3;
    private int failedNotificationAttempts;
    private List<NotificationChannel> channels = new ArrayList<>();

    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();
    private Instant updatedAt;


    private Notification(NotificationId id,
                         String eventKey,
                         EventType eventType,
                         NotificationContent content,
                         NotificationRecipient recipient,
                         NotificationStatus status,
                         Instant updatedtAt,
                         String cancelReason,
                         String gateway,
                         String gatewayIp,
                         Instant receivedAt,
                         Instant sentAt,
                         Instant cancelledAt,
                         Instant failedAt,
                         int retryCount,
                         int maxRetries,
                         int failedNotificationAttempts,
                         List<NotificationChannel> channels
                         ) {

        this.id = Objects.requireNonNull(id, "id");
        this.eventKey = Objects.requireNonNull(eventKey, "eventKey");
        this.eventType = Objects.requireNonNull(eventType, "eventType");
        this.content = Objects.requireNonNull(content, "content");
        this.recipient = Objects.requireNonNull(recipient, "recipient");
        this.status = Objects.requireNonNull(status, "status");
        this.receivedAt = receivedAt;
        this.sentAt = sentAt;
        this.cancelledAt = cancelledAt;
        this.failedAt = failedAt;
        this.retryCount = retryCount;
        this.cancelReason = cancelReason;
        this.gateway = gateway;
        this.gatewayIp = gatewayIp;
        this.maxRetries = maxRetries;
        this.failedNotificationAttempts = failedNotificationAttempts;
        this.updatedAt = updatedtAt;
        this.channels = channels;
    }


    public static Notification receive(NotificationId id,
                                       String eventKey,
                                       EventType eventType,
                                       NotificationContent content,
                                       NotificationRecipient recipient) {

        Notification n = new Notification(
                id,
                eventKey,
                eventType,
                content,
                recipient,
                NotificationStatus.PENDING,
                Instant.now(),
                null,
                null,
                null,
                Instant.now(),
                Instant.now(),
                Instant.now(),
                Instant.now(),
                0,
                3,
                0,
                new ArrayList<>());
        n.recordEvent(new NotificationReceivedEvent(n.id, n.receivedAt));
        return n;
    }

    // Rehydrate (from repository)
    public static Notification rehydrate( NotificationId id, String eventKey, EventType eventType,
                                          NotificationContent content, NotificationRecipient recipient,
                                          NotificationStatus status, String cancelReason, Instant updatedAt,
                                          String gateway, String gatewayIp, Instant receivedAt, Instant sentAt,
                                          Instant cancelledAt,Instant failedAt, int retryCount, int maxRetries,
                                          int failedNotificationAttempts){

        Notification n = new Notification(id,eventKey,eventType,content,recipient,status,
                updatedAt,cancelReason,gateway,gatewayIp,receivedAt,sentAt,cancelledAt,failedAt,retryCount,
                maxRetries,failedNotificationAttempts, new ArrayList<>()
        );
        // Clear any uncommitted events since this instance was rehydrated from the database
        n.clearUncommittedEvents();

        return n;
    }



//DOMAIN BEHAVIORS
    public void markAsSent(String gateway, String gatewayIp) {
        if (isSent()) {
            throw new NotificationAlreadySentException("Notification already sent: " + id);
        }
        if (status == NotificationStatus.FAILED) {
            throw new IllegalStateException("Cannot mark a failed notification as sent");
        }
        this.status = NotificationStatus.SENT;
        this.gateway = gateway;
        this.gatewayIp = gatewayIp;
        this.sentAt = Instant.now();
        recordEvent(new NotificationSentEvent(id, sentAt));
    }



    public void markAsFailed(Instant failedAt) {
        if (isSent()) {
            throw new NotificationAlreadySentException("Cannot mark a sent notification as failed");
        }

        this.status = NotificationStatus.FAILED;
        this.retryCount++;
        this.failedAt = failedAt;
        touch();
        recordEvent(new NotificationFailedEvent(id, retryCount));
    }

    public void cancelNotification(String reason) {
        if (status == NotificationStatus.SENT) {
            throw new IllegalStateException("Cannot cancel a notification that is already sent, delivered, or read");
        }

        this.status = NotificationStatus.CANCELLED;
        this.cancelReason = reason;
        this.cancelledAt = Instant.now();
      //  recordEvent(new NotificationCancelledEvent(this.id, reason, cancelledAt));
    }

    public boolean isCancellable() {
        return !(status == NotificationStatus.SENT);
    }

    public boolean canRetry() {
        return retryCount < maxRetries && status == NotificationStatus.FAILED;
    }

    public void resetFailedNotificationAttempts() {
        if (this.failedNotificationAttempts != 0) {
            this.failedNotificationAttempts = 0;
            touch();
            recordEvent(new NotificationFailedAttemptsResetEvent(id));
        }
    }

    public Notification retry() {
        if (status != NotificationStatus.FAILED) {
            throw new IllegalStateException("Only failed notifications can be retried.");
        }
        this.retryCount++;
        this.status = NotificationStatus.PENDING;
        touch();
        return this;
    }
    public void softDelete(String reason) {
        if (this.status != NotificationStatus.DELETED) {
            this.status = NotificationStatus.DELETED;
            touch();
            recordEvent(new NotificationDeletedEvent(id, reason));
        }
    }

    public void restoreFromDelete() {
        if (this.status == NotificationStatus.DELETED) {
            this.status = NotificationStatus.ACTIVE;
            touch();
            recordEvent(new NotificationRestoredEvent(id));
        }
    }



    public boolean isSent() {
        return status == NotificationStatus.SENT;
    }

    public boolean isFailed() {
        return this.status == NotificationStatus.FAILED;
    }

    public boolean isPending() {
        return this.status == NotificationStatus.PENDING;
    }

    public boolean isCancelled() {
        return this.status == NotificationStatus.CANCELLED;
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    public void recordEvent(DomainEvent e) {
        uncommittedEvents.add(e);
    }

    private void clearUncommittedEvents() {
        this.uncommittedEvents.clear();
    }

    public List<DomainEvent> pullUncommittedEvents() {
        List<DomainEvent> copy = new ArrayList<>(uncommittedEvents);
        uncommittedEvents.clear();
        return copy;
    }






    public NotificationId getId() { return id; }
    public String getEventKey() { return eventKey; }
    public NotificationRecipient getRecipient() { return recipient; }
    public NotificationContent getContent() { return content; }
    public NotificationStatus getStatus() { return status; }
    public void setStatus(NotificationStatus status) {
        this.status = status;
    }
    public EventType getEventType() { return eventType; }
    public Instant getReceivedAt() { return receivedAt; }
    public Instant getSentAt() { return sentAt; }
    public Instant getCancelledAt() { return cancelledAt; }
    public Instant getFailedAt() { return failedAt; }
    public int getRetryCount() { return retryCount; }
   public String getCancelReason() { return cancelReason; }
    public int getMaxRetries() { return maxRetries; }
    public String getGateway() { return gateway; }
    public String getGatewayIp() { return gatewayIp; }
    public int getFailedNotificationAttempts() { return failedNotificationAttempts; }
    public Instant getUpdatedAt() { return updatedAt; }
    public List<NotificationChannel> getChannels() {
        return channels;
    }
}



