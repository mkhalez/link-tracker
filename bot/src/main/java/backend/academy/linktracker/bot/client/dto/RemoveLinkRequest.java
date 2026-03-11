package backend.academy.linktracker.bot.client.dto;

import org.hibernate.validator.constraints.URL;

public record RemoveLinkRequest(@URL String uri) {}
