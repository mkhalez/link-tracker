package backend.academy.linktracker.bot.domain.models;

import java.net.URI;

public record UserDomain(UserState state, URI temporaryLink, String initiatorCommand) {

    public static UserDomain defaultContext() {
        return new UserDomain(UserState.DEFAULT, null, null);
    }
}
