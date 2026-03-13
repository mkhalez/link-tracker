package backend.academy.linktracker.scrapper.controllers.dto;

import backend.academy.linktracker.scrapper.infrastructure.validation.LinkValidate;

public record RemoveLinkRequest(@LinkValidate String uri) {}
