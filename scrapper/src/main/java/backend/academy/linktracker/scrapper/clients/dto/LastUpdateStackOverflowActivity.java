package backend.academy.linktracker.scrapper.clients.dto;

import backend.academy.linktracker.scrapper.dto.LastUpdateStackOverflowItem;
import java.util.List;

public record LastUpdateStackOverflowActivity(List<LastUpdateStackOverflowItem> items) {}
