package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.rate-limiter")
@AllArgsConstructor
@Getter
@Validated
public class RateLimiterAndCaffeineCacheProperties {
    @Positive
    private int maxCacheSize;

    @Positive
    private int cacheTtlAfterAccessSS;

    @Positive
    private int refillTimeSS;

    @Positive
    private int maxTimeToRequest;
}
