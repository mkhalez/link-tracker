package backend.academy.linktracker.bot.repository.inmemory;

import backend.academy.linktracker.bot.domain.models.User;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.IContextRepository;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class ContextRepositoryInMemoryImpl implements IContextRepository {
    private final Map<Long, User> contexts = new HashMap<>();

    @Override
    public void updateState(long chatId, UserState state, URI link, String initiatorCommand) {
        log.atInfo()
                .addKeyValue("action", "update context")
                .addKeyValue("chat id", chatId)
                .addKeyValue("link", link)
                .log();

        contexts.put(chatId, new User(state, link, initiatorCommand));
    }

    @Override
    public User getContext(long chatId) {
        log.atInfo()
                .addKeyValue("action", "get context")
                .addKeyValue("chat id", chatId)
                .log();

        return contexts.getOrDefault(chatId, User.defaultContext());
    }

    @Override
    public void reset(long id) {
        log.atInfo()
                .addKeyValue("action", "reset context")
                .addKeyValue("chat id", id)
                .log();

        contexts.remove(id);
    }
}
