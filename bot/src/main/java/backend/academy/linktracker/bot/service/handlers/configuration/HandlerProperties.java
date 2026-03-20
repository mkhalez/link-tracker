package backend.academy.linktracker.bot.service.handlers.configuration;

import jakarta.validation.Valid;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.handlers")
@Validated
public record HandlerProperties(
    @Valid CommandConfig start,
    @Valid CommandConfig help,
    @Valid ErrorCommandConfig error,
    @Valid TrackConfig track
) {}
