package backend.academy.linktracker.bot.repository.valkey;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.properties.ValKeyProperty;
import io.valkey.springframework.data.valkey.core.ValkeyTemplate;
import java.net.URI;
import java.time.Duration;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ValKeyContextRepository implements ContextRepository {
    private final ValkeyTemplate<String, UserDomain> valkeyTemplate;
    private final ValKeyProperty valKeyProperty;

    @Override
    public void updateState(long chatId, UserState state, URI link, String initiatorCommand) {
        valkeyTemplate
                .opsForValue()
                .set(
                        String.valueOf(chatId),
                        new UserDomain(state, link, initiatorCommand),
                        Duration.ofMinutes(valKeyProperty.getTtl()));
    }

    @Override
    public UserDomain getContext(long chatId) {
        var currentUserDomain = valkeyTemplate.opsForValue().get(String.valueOf(chatId));

        if (currentUserDomain == null) {
            currentUserDomain = UserDomain.defaultContext();
            valkeyTemplate
                    .opsForValue()
                    .set(String.valueOf(chatId), currentUserDomain, Duration.ofMinutes(valKeyProperty.getTtl()));
        }

        return currentUserDomain;
    }

    @Override
    public void reset(long id) {
        valkeyTemplate.delete(String.valueOf(id));
    }
}
