package backend.academy.linktracker.bot.repository.inmemory;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class ContextRepositoryInMemoryImpl implements ContextRepository {
    private final Map<Long, UserDomain> contexts = new HashMap<>();

    @Override
    public void updateState(long chatId, UserState state, URI link, String initiatorCommand) {
        log.atInfo()
                .addKeyValue("action", "update context")
                .addKeyValue("chat id", chatId)
                .addKeyValue("link", link)
                .log();

        contexts.put(chatId, new UserDomain(state, link, initiatorCommand));
    }

    @Override
    public UserDomain getContext(long chatId) {
        log.atInfo()
                .addKeyValue("action", "get context")
                .addKeyValue("chat id", chatId)
                .log();

        return contexts.getOrDefault(chatId, UserDomain.defaultContext());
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
