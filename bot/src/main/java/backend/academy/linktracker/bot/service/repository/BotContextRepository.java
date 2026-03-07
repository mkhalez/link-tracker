package backend.academy.linktracker.bot.service.repository;

import backend.academy.linktracker.bot.service.repository.interfaces.UserContextRepository;
import org.springframework.stereotype.Repository;
import java.util.HashMap;
import java.util.Map;

@Repository
public class BotContextRepository implements UserContextRepository {
    private final Map<Long, UserContext> contexts = new HashMap<>();
    @Override
    public void updateState(long chatId,  UserState state, String link, String initiatorCommand) {
        contexts.put(chatId, new UserContext(state, link, initiatorCommand));
    }

    @Override
    public UserContext getContext(long chatId) {
        return contexts.getOrDefault(chatId, UserContext.defaultContext());
    }

    @Override
    public void reset(long id) {
        contexts.remove(id);
    }
}
