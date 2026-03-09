package backend.academy.linktracker.scrapper.controllers.dto;

import java.util.List;

public record ListLinksResponse(List<LinkResponse> linkResponses, int size) {}
