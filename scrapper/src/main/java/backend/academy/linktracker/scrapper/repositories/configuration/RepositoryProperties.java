package backend.academy.linktracker.scrapper.repositories.configuration;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.repository")
@Validated
public record RepositoryProperties(@Positive int chatsLimit, @Positive int linksLimit) {}
