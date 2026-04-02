package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import java.net.URI;

@AllArgsConstructor
public class SqlSubscriptionRepositoryImpl implements SubscriptionRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void removeSubscription(long chatId, URI link) {
        String REMOVE_SUBSCRIPTION_SQL = """
                DELETE FROM links_chats
                WHERE chat_id = ? AND link_id = ?
                """;

        int linkId = geLinkId(link.toString());

        jdbcTemplate.update(REMOVE_SUBSCRIPTION_SQL, chatId, linkId);
    }

    @Override
    public void removeSubscriptionsOfChat(long chatId) {
        String REMOVE_ALL_SUBSCRIPTION_OF_CHAT_SQL = """
                                            DELETE FROM links_chats
                                            WHERE chat_id = ?
                                            """;

        jdbcTemplate.update(REMOVE_ALL_SUBSCRIPTION_OF_CHAT_SQL, chatId);
    }

    private int geLinkId(String link) {
        String GET_LINK_ID_SQL = """
                        SELECT id FROM links
                        WHERE link = ?
                    """;

        return jdbcTemplate.queryForObject(GET_LINK_ID_SQL, Integer.class, link);
    }

    @Override
    public boolean containsSubscription(long chatId, URI link) {
        String CHECK_CONTAINS_SUBSCRIPTION_SQL = """
            SELECT EXISTS (
            SELECT 1 FROM links_chats as lc
            JOIN links as l ON lc.link_id = l.id
            WHERE l.link = ? AND lc.chat_id = ?)
            """;
        return jdbcTemplate.queryForObject(CHECK_CONTAINS_SUBSCRIPTION_SQL, Boolean.class, link.toString(), chatId);
    }

    @Override
    public boolean containsSubscriptionWithLink(URI link) {
        String CHECK_CONTAINS_SUBSCRIPTION_SQL = """
                                        SELECT EXISTS (
                                        SELECT 1 FROM links_chats as lc
                                        JOIN links as l ON lc.link_id = l.id
                                        WHERE l.link = ?)
                                        """;

        return jdbcTemplate.queryForObject(CHECK_CONTAINS_SUBSCRIPTION_SQL, Boolean.class, link.toString());
    }

    @Override
    public void addSubscription(long chatId, URI link) {
        String addSubscriptionToChatsLinksTable = """
                                        INSERT INTO links_chats (chat_id, link_id)
                                        VALUES (?, ?)
                                        """;
        int linkId = geLinkId(link.toString());

        jdbcTemplate.update(addSubscriptionToChatsLinksTable, chatId, linkId);
    }
}
