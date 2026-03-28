package backend.academy.linktracker.bot.domain.models;

import java.net.URI;

public record User(UserState state, URI temporaryLink, String initiatorCommand) {

    public static User defaultContext() {
        return new User(UserState.DEFAULT, null, null);
    }
}
