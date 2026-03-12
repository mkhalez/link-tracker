package backend.academy.linktracker.scrapper.controllers.dto;

import java.util.List;

public record ListLinksResponse(List<LinkResponse> links, int size) {}
