package backend.academy.linktracker.bot.service.repository.interfaces;

import backend.academy.linktracker.bot.service.repository.UserContext;
import backend.academy.linktracker.bot.service.repository.UserState;

public interface UserContextRepository {
    public void updateState(long chatId, UserState state, String link, String initiatorCommand);
    public UserContext getContext(long chatId);
    public void reset(long id);
}
