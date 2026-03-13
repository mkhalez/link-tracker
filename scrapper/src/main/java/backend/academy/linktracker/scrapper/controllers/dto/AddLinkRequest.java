package backend.academy.linktracker.scrapper.controllers.dto;

import backend.academy.linktracker.scrapper.infrastructure.validation.LinkValidate;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AddLinkRequest(
        @LinkValidate String link, @NotNull List<String> tags) {}
