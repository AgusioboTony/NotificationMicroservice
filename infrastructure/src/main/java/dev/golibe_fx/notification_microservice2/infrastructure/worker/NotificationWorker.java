//package dev.golibe_fx.notification_microservice2.infrastructure.worker;
//
//
//import dev.golibe_fx.notification_microservice2.application.usecases.NotificationManagementUseCase;
//import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//import reactor.core.scheduler.Schedulers;
//
//@Component
//public class NotificationWorker {
//
//    private final NotificationManagementUseCase notificationUseCase;
//
//    public NotificationWorker(NotificationManagementUseCase notificationUseCase) {
//        this.notificationUseCase = notificationUseCase;
//    }
//
//
//     //This method runs every 10 seconds and checks for pending notifications.
//     //It processes them asynchronously using Reactor.
//
//    @Scheduled(fixedDelay = 10_000)
//    public void processPendingNotifications() {
//        notificationUseCase.findAllPending()
//                .publishOn(Schedulers.boundedElastic())
//                .flatMap(notification ->
//                        notificationUseCase.processAndSendNotification(notification.getId())
//                                .onErrorResume(ex -> {
//                                    System.err.println(" Failed to process notification "
//                                            + notification.getId() + ": " + ex.getMessage());
//                                    return Mono.empty();
//                                })
//
//
//                )
//                .doOnSubscribe(sub -> System.out.println("Checking for pending notifications..."))
//                .doOnComplete(() -> System.out.println("Done processing pending notifications."))
//                .subscribe();
//    }
//}
