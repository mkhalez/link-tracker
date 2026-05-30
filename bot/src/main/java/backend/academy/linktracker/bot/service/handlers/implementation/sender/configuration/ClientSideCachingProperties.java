package backend.academy.linktracker.bot.service.handlers.implementation.sender.configuration;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "valkey.client-side-caching")
@Validated
@AllArgsConstructor
@Getter
public class ClientSideCachingProperties {
    @Positive
    private int maxCacheKb;

    @Positive
    private int entryTtlMs;
}
