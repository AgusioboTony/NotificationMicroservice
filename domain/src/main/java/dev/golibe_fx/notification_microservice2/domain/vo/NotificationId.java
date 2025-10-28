package dev.golibe_fx.notification_microservice2.domain.vo;

import java.util.Objects;
import java.util.UUID;

public class NotificationId {

    private final UUID id;

    public NotificationId(UUID id) {
        this.id = Objects.requireNonNull(id, "id");
    }

    public static NotificationId generate() {
        return new NotificationId(UUID.randomUUID());
    }

    public static NotificationId from(UUID id) {
        return new NotificationId(id);
    }

    public UUID getValue() {
        return id;
    }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof NotificationId)) return false;
            NotificationId notificationId = (NotificationId) o;
            return Objects.equals(id, notificationId.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "NotificationId{" +
                    "id=" + id +
                    '}';
        }

}
