package dev.golibe_fx.notification_microservice2.application.ports.out;

import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
import dev.golibe_fx.notification_microservice2.domain.vo.GatewayResponse;
import reactor.core.publisher.Mono;

//This is an interface that defines how notifications are sent to a specific channel
public interface NotificationSenderOutputPort {

     GatewayResponse  send(Notification notification);



}
