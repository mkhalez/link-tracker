package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.Positive;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.fault-tolerance")
@AllArgsConstructor
@Getter
@Validated
public class FaultToleranceProperties {
    @Positive
    private int grpcServicesTimeoutMs;

    private Set<String> retryableExceptionCodes;
}
