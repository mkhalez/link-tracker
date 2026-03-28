package backend.academy.linktracker.bot.domain.repositories;

import backend.academy.linktracker.bot.domain.models.User;
import backend.academy.linktracker.bot.domain.models.UserState;
import java.net.URI;

public interface IContextRepository {
    void updateState(long chatId, UserState state, URI link, String initiatorCommand);

    User getContext(long chatId);

    void reset(long id);
}
