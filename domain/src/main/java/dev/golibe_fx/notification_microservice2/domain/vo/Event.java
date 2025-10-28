package dev.golibe_fx.notification_microservice2.domain.vo;

import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.exception.ValidationException;
import dev.golibe_fx.notification_microservice2.domain.specification.EmailFormatSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PhoneNumberSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PushTokenSpecification;

import java.util.Map;
import java.util.Objects;

//What i receive will be deserialized into this Event object from the outside world through the service
public class Event {

    private final EventType eventType;       // The type of event
    private final String eventKey;           // Unique identifier
    private final Map<String, Object> body;  // Flexible object payload for event data

    public Event(EventType eventType, String eventKey, Map<String, Object> body,
                 EmailFormatSpecification emailSpec,
                 PhoneNumberSpecification phoneSpec,
                 PushTokenSpecification pushSpec) {
        this.eventType = Objects.requireNonNull(eventType, "eventType cannot be null");
        this.eventKey = Objects.requireNonNull(eventKey, "eventKey cannot be null");
        this.body = body;

        if (body == null || body.isEmpty()) {
            return;
        }


        String email = (String) body.get("email");
        String phone = (String) body.get("phoneNumber");
        String pushToken = (String) body.get("pushToken");
        String message = (String) body.get("message");

        if (email != null && !emailSpec.isSatisfiedBy(email)) {
            throw new ValidationException("Invalid email format");
        }
        if (phone != null && !phoneSpec.isSatisfiedBy(phone)) {
            throw new ValidationException("Invalid phone number");
        }
        if (pushToken != null && !pushSpec.isSatisfiedBy(pushToken)) {
            throw new ValidationException("Invalid push token");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new ValidationException("Message cannot be empty");
        }


    }


    public EventType getEventType() {
        return eventType;
    }

    public String getEventKey() {
        return eventKey;
    }

    public Map<String, Object> getBody() {
        return body;
    }

    @Override
    public String toString() {
        return "Event{" +
                "eventType=" + eventType +
                ", eventKey='" + eventKey + '\'' +
                ", body=" + body +
                '}';
    }
}
