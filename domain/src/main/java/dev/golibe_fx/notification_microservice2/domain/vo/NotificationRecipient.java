package dev.golibe_fx.notification_microservice2.domain.vo;

import dev.golibe_fx.notification_microservice2.domain.specification.EmailFormatSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PhoneNumberSpecification;
import dev.golibe_fx.notification_microservice2.domain.specification.PushTokenSpecification;

import java.util.Objects;

public class NotificationRecipient {

    private final String email;
    private final String phoneNumber;
    private final String pushToken;

    public NotificationRecipient(
            EmailFormatSpecification emailSpec,
            PhoneNumberSpecification phoneSpec,
            PushTokenSpecification pushSpec,
            String email,
            String phoneNumber,
            String pushToken) {

        if (email == null && phoneNumber == null && pushToken == null) {
            throw new IllegalArgumentException("At least one recipient channel must be provided");
        }

        if (email != null && !emailSpec.isSatisfiedBy(email)) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        if (phoneNumber != null && !phoneSpec.isSatisfiedBy(phoneNumber)) {
            throw new IllegalArgumentException("Invalid phone: " + phoneNumber);
        }
        if (pushToken != null && !pushSpec.isSatisfiedBy(pushToken)) {
            throw new IllegalArgumentException("Invalid push token: " + pushToken);
        }

        this.email = email;
        this.phoneNumber = phoneNumber;
        this.pushToken = pushToken;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getPushToken() {
        return pushToken;
    }

    @Override
    public String toString() {
        return "NotificationRecipient{" +
                "email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", pushToken='" + pushToken + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NotificationRecipient)) return false;
        NotificationRecipient that = (NotificationRecipient) o;
        return Objects.equals(email, that.email) &&
                Objects.equals(phoneNumber, that.phoneNumber) &&
                Objects.equals(pushToken, that.pushToken);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, phoneNumber, pushToken);
    }
}
