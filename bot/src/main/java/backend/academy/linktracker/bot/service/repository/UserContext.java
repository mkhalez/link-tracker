package backend.academy.linktracker.bot.service.repository;

public record UserContext(UserState state, String temporaryLink, String initiatorCommand) {
    public static UserContext defaultContext() {
        return new UserContext(UserState.DEFAULT, null, null);
    }
}
