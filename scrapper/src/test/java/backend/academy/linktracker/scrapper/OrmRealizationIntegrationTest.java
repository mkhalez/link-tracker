package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmChatRepository;
import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmLinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmSubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmTagRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
public class OrmRealizationIntegrationTest extends DataBaseIntegrationAbstractTest {
    @DynamicPropertySource
    static void configurationSqlRealization(DynamicPropertyRegistry registry) {
        registry.add("app.repository.implementation", () -> "orm");
    }

    @Test
    @Override
    void checkInstanceOfRepository() {
        assertThat(chatRepository).isInstanceOf(OrmChatRepository.class);
        assertThat(linkRepository).isInstanceOf(OrmLinkRepository.class);
        assertThat(subscriptionRepository).isInstanceOf(OrmSubscriptionRepository.class);
        assertThat(tagRepository).isInstanceOf(OrmTagRepository.class);
    }
}
