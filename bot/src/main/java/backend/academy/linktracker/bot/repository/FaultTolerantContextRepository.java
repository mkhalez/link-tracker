package backend.academy.linktracker.bot.repository;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
public class FaultTolerantContextRepository implements ContextRepository {
    private final ContextRepository valkeyRepository;
    private final ContextRepository inMemoryRepository;

    public FaultTolerantContextRepository(
            @Qualifier("valkeyRepository") ContextRepository valkeyRepository,
            @Qualifier("inMemoryRepository") ContextRepository inMemoryRepository) {
        this.valkeyRepository = valkeyRepository;
        this.inMemoryRepository = inMemoryRepository;
    }

    @Override
    public void updateState(long chatId, UserState state, URI link, String initiatorCommand) {
        try {
            valkeyRepository.updateState(chatId, state, link, initiatorCommand);
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("event", "fail to update state in valkey repository")
                    .log();

            inMemoryRepository.updateState(chatId, state, link, initiatorCommand);
        }
    }

    @Override
    public UserDomain getContext(long chatId) {
        try {
            return valkeyRepository.getContext(chatId);
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("event", "fail to get context in valkey repository")
                    .log();

            return inMemoryRepository.getContext(chatId);
        }
    }

    @Override
    public void reset(long id) {
        try {
            valkeyRepository.reset(id);
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("event", "fail to reset context in valkey repository")
                    .log();

            inMemoryRepository.reset(id);
        }
    }
}
