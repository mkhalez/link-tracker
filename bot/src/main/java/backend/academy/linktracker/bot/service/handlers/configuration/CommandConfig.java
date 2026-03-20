package backend.academy.linktracker.bot.service.handlers.configuration;

import jakarta.validation.constraints.NotEmpty;

public record CommandConfig(
    @NotEmpty String name,
    @NotEmpty String description,
    @NotEmpty String response) {
}
