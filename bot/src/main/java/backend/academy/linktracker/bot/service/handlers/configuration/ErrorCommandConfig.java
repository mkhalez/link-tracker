package backend.academy.linktracker.bot.service.handlers.configuration;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.validation.annotation.Validated;

public record ErrorCommandConfig(
    @NotEmpty String response) {}
