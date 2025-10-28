
package dev.golibe_fx.notification_microservice2.infrastructure.adapters.output.postgre.entity;

import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "notifications")
public class NotificationEntityJpa {

    @Id
    @Column(name = "notification_id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "event_key", nullable = false)
    private String eventKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventType eventType;

    // Flattened recipient: store only one channel value (email, phone, or push)
    @Column(name = "recipient", nullable = false)
    private String recipient;

    // Flattened content: store only the body
    @Column(name = "content_body", nullable = false, length = 2000)
    private String contentBody;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status;

    private String gateway;
    private String gatewayIp;

    private Instant lastAttemptAt;
    private Instant receivedAt;
    private Instant sentAt;
    private Instant failedAt;

    private int retryCount;
    private int maxRetries;

    public NotificationEntityJpa() {}

    // === Setters for mapping from Domain ===
    public void setId(UUID id) { this.id = id; }
    public void setEventKey(String eventKey) { this.eventKey = eventKey; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }

    // Flattened VOs
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public void setContentBody(String contentBody) { this.contentBody = contentBody; }

    public void setStatus(NotificationStatus status) { this.status = status; }
    public void setGateway(String gateway) { this.gateway = gateway; }
    public void setGatewayIp(String gatewayIp) { this.gatewayIp = gatewayIp; }
    public void setLastAttemptAt(Instant lastAttemptAt) { this.lastAttemptAt = lastAttemptAt; }
    public void setReceivedAt(Instant receivedAt) { this.receivedAt = receivedAt; }
    public void setSentAt(Instant sentAt) { this.sentAt = sentAt; }
    public void setFailedAt(Instant failedAt) { this.failedAt = failedAt; }
    public void setRetryCount(int retryCount) { this.retryCount = retryCount; }
    public void setMaxRetries(int maxRetries) { this.maxRetries = maxRetries; }

}
