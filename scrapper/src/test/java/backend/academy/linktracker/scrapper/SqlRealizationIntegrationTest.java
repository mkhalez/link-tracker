package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.repositories.rawsql.SqlChatRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlLinkRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlSubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlTagRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
public class SqlRealizationIntegrationTest extends DataBaseIntegrationAbstractTest {
    @DynamicPropertySource
    static void configurationSqlRealization(DynamicPropertyRegistry registry) {
        registry.add("app.repository.implementation", () -> "sql");
    }

    @Test
    @Override
    void checkInstanceOfRepository() {
        assertThat(chatRepository).isInstanceOf(SqlChatRepository.class);
        assertThat(linkRepository).isInstanceOf(SqlLinkRepository.class);
        assertThat(subscriptionRepository).isInstanceOf(SqlSubscriptionRepository.class);
        assertThat(tagRepository).isInstanceOf(SqlTagRepository.class);
    }
}
