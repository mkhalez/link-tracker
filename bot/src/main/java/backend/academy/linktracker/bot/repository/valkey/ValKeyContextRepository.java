package backend.academy.linktracker.bot.repository.valkey;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import io.valkey.springframework.data.valkey.core.ValkeyTemplate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import java.net.URI;

@RequiredArgsConstructor
public class ValKeyContextRepository implements ContextRepository {
    private final ValkeyTemplate<String, UserDomain> valkeyTemplate;

    @Override
    public void updateState(long chatId, UserState state, URI link, String initiatorCommand) {
        valkeyTemplate.opsForValue().set(String.valueOf(chatId), new UserDomain(state, link, initiatorCommand));
    }

    @Override
    public UserDomain getContext(long chatId) {
        var currentUserDomain =  valkeyTemplate.opsForValue().get(String.valueOf(chatId));

        if(currentUserDomain == null) {
            currentUserDomain =  UserDomain.defaultContext();
            valkeyTemplate.opsForValue().set(String.valueOf(chatId),currentUserDomain);
        }

        return currentUserDomain;
    }

    @Override
    public void reset(long id) {
        valkeyTemplate.delete(String.valueOf(id));
    }
}
