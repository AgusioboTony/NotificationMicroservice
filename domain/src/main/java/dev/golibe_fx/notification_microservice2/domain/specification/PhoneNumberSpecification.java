package dev.golibe_fx.notification_microservice2.domain.specification;

import java.util.regex.Pattern;

public class PhoneNumberSpecification implements Specification<String> {
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9]{10,15}$"); // E.164 format

    @Override
    public boolean isSatisfiedBy(String phoneNumber) {
        return phoneNumber != null && PHONE_PATTERN.matcher(phoneNumber).matches();
    }
}
