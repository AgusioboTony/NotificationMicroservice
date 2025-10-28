open module application {
    exports dev.golibe_fx.notification_microservice2.application.ports.out;
    exports dev.golibe_fx.notification_microservice2.application.ports.in;
    exports dev.golibe_fx.notification_microservice2.application.usecases;



    requires java.base;
    requires transitive domain;

    requires reactor.core;
    requires lombok;
}
