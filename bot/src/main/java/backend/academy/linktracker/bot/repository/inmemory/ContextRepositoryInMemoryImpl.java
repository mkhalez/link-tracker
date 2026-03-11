package backend.academy.linktracker.bot.repository.inmemory;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.IContextRepository;
import org.springframework.stereotype.Repository;
import java.util.HashMap;
import java.util.Map;

@Repository
public class ContextRepositoryInMemoryImpl implements IContextRepository {
    private final Map<Long, UserDomain> contexts = new HashMap<>();
    @Override
    public void updateState(long chatId, UserState state, String link, String initiatorCommand) {
        contexts.put(chatId, new UserDomain(state, link, initiatorCommand));
    }

    @Override
    public UserDomain getContext(long chatId) {
        return contexts.getOrDefault(chatId, UserDomain.defaultContext());
    }

    @Override
    public void reset(long id) {
        contexts.remove(id);
    }
}
