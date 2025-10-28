package dev.golibe_fx.notification_microservice2.domain.vo;

import dev.golibe_fx.notification_microservice2.domain.specification.ValidContentSpecification;

import java.util.Objects;

public class NotificationContent {

    private final String subject;   // Derived from EventType (e.g. "Welcome to GolibeFX!")
    private final String template;  // Derived from EventType (e.g. "templates/welcome_email.html")
    private final String body;      // The actual message content (e.g. personalized message)

    public NotificationContent(
            ValidContentSpecification contentSpec,
            String subject,
            String template,
            String body
    ) {
        Objects.requireNonNull(contentSpec, "Notification content specification must not be null");
        Objects.requireNonNull(subject, "Subject cannot be null");
        Objects.requireNonNull(template, "Template cannot be null");
        Objects.requireNonNull(body, "Body cannot be null");

        // Validate via domain specification (content rules)
        if (!contentSpec.isSatisfiedBy(body)) {
            throw new IllegalArgumentException("Invalid content: body cannot be null");
        }

        this.subject = subject;
        this.template = template;
        this.body = body;
    }

    public String getSubject() {
        return subject;
    }

    public String getTemplate() {
        return template;
    }

    public String getBody() {
        return body;
    }

    @Override
    public String toString() {
        return "NotificationContent{" +
                "subject='" + subject + '\'' +
                ", template='" + template + '\'' +
                ", body='" + body + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NotificationContent)) return false;
        NotificationContent that = (NotificationContent) o;
        return Objects.equals(subject, that.subject) &&
                Objects.equals(template, that.template) &&
                Objects.equals(body, that.body);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subject, template, body);
    }
}
