package backend.academy.linktracker.scrapper.controllers.dto;

import org.hibernate.validator.constraints.URL;

public record RemoveLinkRequest(@URL String link) {}
