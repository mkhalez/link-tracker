package backend.academy.linktracker.bot.domain.repositories;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;

public interface IContextRepository {
    void updateState(long chatId, UserState state, String link, String initiatorCommand);

    UserDomain getContext(long chatId);

    void reset(long id);
}
