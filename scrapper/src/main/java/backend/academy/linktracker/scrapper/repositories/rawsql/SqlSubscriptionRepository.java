package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.dto.LinkSubscriptionWithLastDateOfUpdate;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import java.net.URI;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@AllArgsConstructor
public class SqlSubscriptionRepository implements SubscriptionRepository {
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
    public void addSubscription(long chatId, URI link) {
        String ADD_SUBSCRIPTION_TO_CHATS_LINKS_TABLE = """
                                        INSERT INTO links_chats (chat_id, link_id)
                                        VALUES (?, ?)
                                        """;
        int linkId = geLinkId(link.toString());

        jdbcTemplate.update(ADD_SUBSCRIPTION_TO_CHATS_LINKS_TABLE, chatId, linkId);
    }

    @Override
    public SubscribersBatch getSubscribers(int processIdentifier, int limit) {
        String GET_SUBSCRIBERS_OF_LINK_SQL = """
                                    SELECT l.link, lc.chat_id, lc.link_id, l.updated_date_time, lc.id
                                    FROM links as l
                                    JOIN links_chats as lc ON lc.link_id = l.id
                                    WHERE lc.id > ?
                                    ORDER BY lc.id
                                    LIMIT ?
                                    """;


        return jdbcTemplate.query(
            GET_SUBSCRIBERS_OF_LINK_SQL,
            (ResultSetExtractor<SubscribersBatch>) rs -> getSubscribersFromResultSet(rs, processIdentifier),
            processIdentifier,
            limit);
    }

    private SubscribersBatch getSubscribersFromResultSet(ResultSet rs, long processIndex) throws SQLException {
        Map<URI, LinkSubscriptionWithLastDateOfUpdate> subscribers = new HashMap<>();
        long currentProcessIndex = processIndex;

        while (rs.next()) {
            currentProcessIndex = rs.getLong("id");
            URI link = URI.create(rs.getString("link"));
            LinkSubscriptionWithLastDateOfUpdate linkSubscriptionWithLastDateOfUpdate = subscribers.get(link);

            if(linkSubscriptionWithLastDateOfUpdate == null) {
                long linkId = rs.getLong("link_id");
                OffsetDateTime lastUpdate =  rs.getObject("updated_date_time", OffsetDateTime.class);
                linkSubscriptionWithLastDateOfUpdate = new LinkSubscriptionWithLastDateOfUpdate(
                    link,
                    linkId,
                    lastUpdate,
                    new ArrayList<>());

                subscribers.put(link, linkSubscriptionWithLastDateOfUpdate);
            }

            long chatId = rs.getLong("chat_id");
            linkSubscriptionWithLastDateOfUpdate.getChatIds().add(chatId);
        }

        return new SubscribersBatch(subscribers, (int)currentProcessIndex);
    }
}
