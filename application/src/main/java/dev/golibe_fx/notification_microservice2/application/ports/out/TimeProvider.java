package dev.golibe_fx.notification_microservice2.application.ports.out;

import java.time.Instant;

public interface TimeProvider {
    Instant now();
}
