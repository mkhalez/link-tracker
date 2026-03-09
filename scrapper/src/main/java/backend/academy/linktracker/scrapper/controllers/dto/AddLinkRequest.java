package backend.academy.linktracker.scrapper.controllers.dto;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.URL;
import java.net.URI;
import java.util.List;

public record AddLinkRequest(@NotNull @URL String link, @NotNull List<String> tags) {}
