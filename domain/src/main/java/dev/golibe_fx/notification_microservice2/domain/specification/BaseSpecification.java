package dev.golibe_fx.notification_microservice2.domain.specification;

import java.util.Objects;
import java.util.function.Predicate;

public abstract class BaseSpecification<T> implements Specification<T> {

    @Override
    public abstract boolean isSatisfiedBy(T candidate);


    public static <T> Specification<T> fromPredicate(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Predicate cannot be null");
        return predicate::test;
    }
}
