package backend.academy.linktracker.scrapper.repositories.configuration;

import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.NotificationEventRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.properties.NotificationEventProperties;
import backend.academy.linktracker.scrapper.repositories.orm.JpaChatRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaLinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaNotificationEventRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaSubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaTagRepository;
import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmChatRepository;
import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmLinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmNotificationEventRepository;
import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmSubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.orm.implementation.OrmTagRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlChatRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlLinkRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlNotificationEventRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlSubscriptionRepository;
import backend.academy.linktracker.scrapper.repositories.rawsql.SqlTagRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@Configuration
public class RepositoryConfig {
    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "sql")
    public ChatRepository sqlChatRepository(JdbcTemplate jdbcTemplate) {
        return new SqlChatRepository(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "sql")
    public LinkRepository sqlLinkRepository(
            JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        return new SqlLinkRepository(jdbcTemplate, namedParameterJdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "sql")
    public SubscriptionRepository sqlSubscriptionRepository(JdbcTemplate jdbcTemplate) {
        return new SqlSubscriptionRepository(jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "sql")
    public TagRepository sqlTagRepository(
            JdbcTemplate jdbcTemplate, NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        return new SqlTagRepository(jdbcTemplate, namedParameterJdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "sql")
    public NotificationEventRepository sqlNotificationEventRepository(NotificationEventProperties notificationEventProperties,
                                                                      JdbcTemplate jdbcTemplate) {
        return new SqlNotificationEventRepository(notificationEventProperties, jdbcTemplate);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "orm")
    public ChatRepository ormChatRepository(JpaChatRepository jpaChatRepository) {
        return new OrmChatRepository(jpaChatRepository);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "orm")
    public LinkRepository ormLinkRepository(
            JpaLinkRepository jpaLinkRepository, JpaSubscriptionRepository jpaSubscriptionRepository) {
        return new OrmLinkRepository(jpaLinkRepository, jpaSubscriptionRepository);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "orm")
    public SubscriptionRepository ormSubscriptionRepository(
            JpaSubscriptionRepository jpaSubscriptionRepository,
            JpaLinkRepository jpaLinkRepository,
            JpaChatRepository jpaChatRepository) {
        return new OrmSubscriptionRepository(jpaSubscriptionRepository, jpaLinkRepository, jpaChatRepository);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "orm")
    public TagRepository ormTagRepository(
            JpaChatRepository jpaChatRepository,
            JpaLinkRepository jpaLinkRepository,
            JpaTagRepository jpaTagRepository) {
        return new OrmTagRepository(jpaTagRepository, jpaChatRepository, jpaLinkRepository);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.repository", name = "implementation", havingValue = "orm")
    public NotificationEventRepository ormNotificationEventRepository(NotificationEventProperties notificationEventProperties,
                                                                      JpaNotificationEventRepository jpaNotificationEventRepository) {
        return new OrmNotificationEventRepository(notificationEventProperties, jpaNotificationEventRepository);
    }


}
