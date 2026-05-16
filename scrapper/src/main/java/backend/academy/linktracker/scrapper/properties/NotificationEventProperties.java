package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@ConditionalOnProperty(prefix = "app.notification-event")
@AllArgsConstructor
@Getter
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
