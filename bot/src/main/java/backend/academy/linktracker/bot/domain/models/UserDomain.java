package backend.academy.linktracker.bot.domain.models;

public record UserDomain(UserState state, String temporaryLink, String initiatorCommand) {

    public static UserDomain defaultContext() {
        return new UserDomain(UserState.DEFAULT, null, null);
    }
}
