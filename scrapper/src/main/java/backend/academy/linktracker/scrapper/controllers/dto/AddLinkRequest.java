package backend.academy.linktracker.scrapper.controllers.dto;

import backend.academy.linktracker.scrapper.infrastructure.validation.LinkValidate;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;
import java.net.URI;
import java.util.List;

public record AddLinkRequest(@LinkValidate String link, @NotNull List<String> tags) {}
