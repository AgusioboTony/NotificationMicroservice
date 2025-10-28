package dev.golibe_fx.notification_microservice2.domain.specification;

public class PushTokenSpecification extends BaseSpecification<String> {
    @Override
    public boolean isSatisfiedBy(String token) {

        return token != null ;
    }
}
