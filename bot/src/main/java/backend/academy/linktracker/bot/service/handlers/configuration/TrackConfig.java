package backend.academy.linktracker.bot.service.handlers.configuration;

import jakarta.validation.constraints.NotEmpty;

public record TrackConfig(
    @NotEmpty String name,
    @NotEmpty String description,
    @NotEmpty String linkRequest,
    @NotEmpty String tagsRequest,
    @NotEmpty String cancelMassage
) {}
