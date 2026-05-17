package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.notification-event")
@AllArgsConstructor
@Getter
@Validated
public class NotificationEventProperties {
    @NotEmpty
    private String pendingStatus;

    @NotEmpty
    private String errorStatus;

    @NotEmpty
    private String failMessageType;

    @NotEmpty
    private String successMessageType;
}
