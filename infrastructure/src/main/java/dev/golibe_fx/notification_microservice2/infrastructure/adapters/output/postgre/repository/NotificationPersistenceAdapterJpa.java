package dev.golibe_fx.notification_microservice2.infrastructure.adapters.output.postgre.repository;

//import dev.golibe_fx.notification_microservice2.domain.entities.Notification;
//import dev.golibe_fx.notification_microservice2.domain.enums.NotificationStatus;
//import dev.golibe_fx.notification_microservice2.domain.vo.NotificationId;
//import dev.golibe_fx.notification_microservice2.infrastructure.adapters.output.postgre.entity.NotificationEntityJpa;
//import dev.golibe_fx.notification_microservice2.infrastructure.adapters.output.postgre.mappers.NotificationMapper;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//import reactor.core.scheduler.Schedulers;
//
//import java.util.List;
//import java.util.Optional;
//
////This the primary adapter that implements the output port
//public class NotificationPersistenceAdapterJpa implements  JpaNotificationRepository{
//
//    private final JpaNotificationRepository repository;
//
//    public NotificationPersistenceAdapterJpa(JpaNotificationRepository repository) {
//        this.repository = repository;
//    }
//
//    @Override
//    public Mono<Notification> findById(NotificationId id) {
//        return blocking(() -> repository.findById(id.getValue())
//                .map(NotificationMapper::toDomain)
//                .orElse(null))
//                .flatMap(Mono::justOrEmpty); // turn null into Mono.empty
//    }
//
//    @Override
//    public Flux<Notification> findAllPending(NotificationStatus status) {
//        return List.of();
//
//
//        private <T> Mono<T> blocking(Supplier<T> supplier) {
//            return Mono.fromSupplier(supplier)
//                    .subscribeOn(Schedulers.boundedElastic());
//    }
//}
