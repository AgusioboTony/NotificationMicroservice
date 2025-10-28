package dev.golibe_fx.notification_microservice2.infrastructure.config;

import dev.golibe_fx.notification_microservice2.application.ports.out.NotificationSenderOutputPort;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationChannel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class NotificationSenderConfig {

    @Bean
    public Map<NotificationChannel, NotificationSenderOutputPort> senders(
            EmailSenderAdapter emailSender,
            SmsSenderAdapter smsSender,
            PushSenderAdapter pushSender) {

        return Map.of(
                NotificationChannel.EMAIL, emailSender,
                NotificationChannel.SMS, smsSender,
                NotificationChannel.PUSH, pushSender
        );
    }
}
