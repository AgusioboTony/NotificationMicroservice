package dev.golibe_fx.notification_microservice2.domain.specification;

public class ValidContentSpecification extends BaseSpecification<String> {
    @Override
    public boolean isSatisfiedBy(String event) {
        return event != null;
    }
}



