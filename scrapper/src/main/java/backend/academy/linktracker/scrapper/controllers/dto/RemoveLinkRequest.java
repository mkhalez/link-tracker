package backend.academy.linktracker.scrapper.controllers.dto;

import backend.academy.linktracker.scrapper.infrastructure.validation.LinkValidate;
import org.hibernate.validator.constraints.URL;

public record RemoveLinkRequest(@LinkValidate String link) {}
