package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "scrapper")
@Validated
public record ScrapperProperties(@NotEmpty String url) {}
