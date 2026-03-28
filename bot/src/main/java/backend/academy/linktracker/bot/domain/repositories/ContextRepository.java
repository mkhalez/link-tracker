package backend.academy.linktracker.bot.domain.repositories;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import java.net.URI;

public interface ContextRepository {
    void updateState(long chatId, UserState state, URI link, String initiatorCommand);

    UserDomain getContext(long chatId);

    void reset(long id);
}
