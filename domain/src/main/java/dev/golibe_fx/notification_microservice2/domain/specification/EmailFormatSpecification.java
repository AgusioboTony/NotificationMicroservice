package dev.golibe_fx.notification_microservice2.domain.specification;

import java.util.regex.Pattern;

public class EmailFormatSpecification implements Specification<String> {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    @Override
    public boolean isSatisfiedBy(String email) {

        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }
}

