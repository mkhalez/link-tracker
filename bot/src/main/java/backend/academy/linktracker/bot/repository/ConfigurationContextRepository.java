package backend.academy.linktracker.bot.repository;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.properties.ValKeyProperty;
import backend.academy.linktracker.bot.repository.inmemory.InMemoryContextRepository;
import backend.academy.linktracker.bot.repository.valkey.ValKeyContextRepository;
import io.valkey.springframework.data.valkey.core.ValkeyTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigurationContextRepository {

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "context-repository", havingValue = "valkey")
    public ContextRepository valKeyContextRepository(
            ValkeyTemplate<String, UserDomain> valkeyTemplate, ValKeyProperty valKeyProperty) {
        return new ValKeyContextRepository(valkeyTemplate, valKeyProperty);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "context-repository", havingValue = "inmemory")
    public ContextRepository inmemoryContextRepository() {
        return new InMemoryContextRepository();
    }
}
