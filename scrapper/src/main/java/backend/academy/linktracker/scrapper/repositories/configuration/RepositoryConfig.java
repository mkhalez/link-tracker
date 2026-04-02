package backend.academy.linktracker.scrapper.repositories.configuration;

import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlChatRepositoryImpl;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlLinkRepositoryImpl;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlSubscriptionRepositoryImpl;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlTagRepositoryImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class RepositoryConfig {
    @Bean
    @ConditionalOnProperty(prefix = "app", name = "repository", havingValue = "sql")
    public ChatRepository sqlChatRepository(JdbcTemplate jdbcTemplate) {
        return new SqlChatRepositoryImpl(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "repository", havingValue = "sql")
    public LinkRepository sqlLinkRepository(JdbcTemplate jdbcTemplate) {
        return new SqlLinkRepositoryImpl(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "repository", havingValue = "sql")
    public SubscriptionRepository sqlSubscriptionRepository(JdbcTemplate jdbcTemplate) {
        return new SqlSubscriptionRepositoryImpl(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "repository", havingValue = "sql")
    public TagRepository sqlTagRepository(JdbcTemplate jdbcTemplate) {
        return new SqlTagRepositoryImpl(jdbcTemplate);
    }
}
