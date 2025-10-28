package dev.golibe_fx.notification_microservice2.domain.service;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.enums.EventType;
import dev.golibe_fx.notification_microservice2.domain.enums.NotificationChannel;
import dev.golibe_fx.notification_microservice2.domain.vo.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public interface INotificationManagementService {


    Notification receiveNotification(Event event);

    String resolveSubject(EventType eventType);

    String resolveTemplate(EventType eventType);

    List<NotificationChannel> determineChannels(Notification notification) ;

    Notification registerFailedNotification(Notification notification, Instant failedAt);

    Notification retryNotification(Notification notification);

    Notification resetFailedNotifications(Notification notification);

    Notification softDelete(Notification notification, String reason);
    Notification restore(Notification notification);
    void hardDelete(Notification notification);
    void cancelNotification(Notification notification, String reason);
}

