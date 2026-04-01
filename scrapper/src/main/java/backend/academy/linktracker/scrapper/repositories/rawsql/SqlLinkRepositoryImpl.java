package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.net.URI;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SqlLinkRepositoryImpl implements LinkRepository {
    private final JdbcTemplate jdbcTemplate;

    public SqlLinkRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<LinkDomain> getLinks(long chatId) {
        String sql = """
            SELECT l.id, l.link, l.updated_date_time, t.tag
            FROM links as l
            JOIN links_chats as lc ON lc.link_id = l.id
            LEFT JOIN tags as t ON l.id = t.link_id
            WHERE lc.chat_id = ?
            """;
        return jdbcTemplate.query(sql, this::getListFromResultSet,chatId);
    }

    private List<LinkDomain> getListFromResultSet(ResultSet rs) throws SQLException {
        Map<Integer, LinkDomain> map = new HashMap<>();

        while(rs.next()) {
            int id = rs.getInt("id");
            LinkDomain link = map.get(id);

            if(link == null) {
                link = new LinkDomain(
                    URI.create(rs.getString("link")),
                    new ArrayList<String>(),
                    rs.getObject("updated_date_time", OffsetDateTime.class),
                    id
                );
                map.put(id, link);
            }

            String tag = rs.getString("tag");
            if(tag != null) {
                link.getTags().add(tag);
            }

        }
        return map.values().stream().toList();
    }

    @Override
    public void removeLink(long chatId, URI link) {
        removeSubscription(chatId, link.toString());

        if(!containsSubscription(chatId, link)) {
            removeLinkFromLinkTable(link);
        }
    }

    private void removeLinkFromLinkTable(URI link) {
        String sql = "DELETE FROM links WHERE link = ?";
        jdbcTemplate.update(sql, link.toString());
    }

    @Override
    public boolean containsSubscription(long chatId, URI link) {
        String sql = """
            SELECT EXISTS (
            SELECT 1 FROM links_chats as lc
            JOIN links as l ON lc.link_id = l.id
            WHERE l.link = ? AND lc.chat_id = ?)
            """;
        return jdbcTemplate.queryForObject(sql, Boolean.class, link.toString(), chatId);
    }

    private void removeSubscription(long chatId, String link) {
        String REMOVE_SUBSCRIPTION_SQL = """
                DELETE FROM links_chats
                WHERE chat_id = ? AND link_id = ?
                """;

        int linkId = geLinkId(link);

        jdbcTemplate.update(REMOVE_SUBSCRIPTION_SQL, chatId, linkId);
    }

    private int geLinkId(String link) {
        String GET_LINK_ID_SQL = """
                        SELECT id FROM links
                        WHERE link = ?
                    """;

        return jdbcTemplate.queryForObject(GET_LINK_ID_SQL, Integer.class, link);
    }

    @Override
    public LinkDomain getLinkInformation(URI link, long chatId) {
        String sql = """
                SELECT l.id, l.link, l.updated_date_time, t.tag
                FROM links as l
                JOIN links_chats as lc ON lc.link_id = l.id
                LEFT JOIN tags as t ON t.link_id = l.id
                WHERE l.link = ? AND lc.chat_id = ?
                """;

        return jdbcTemplate.query(sql, this::getLinkDomainFromResultSet, link.toString(), chatId);
    }

    private LinkDomain getLinkDomainFromResultSet(ResultSet rs) throws SQLException {
        LinkDomain linkDomain = null;

        while(rs.next()) {

            if(linkDomain == null) {
                linkDomain = new LinkDomain(
                    URI.create(rs.getString("link")),
                    new ArrayList<String>(),
                    rs.getObject("updated_date_time", OffsetDateTime.class),
                    rs.getInt("id"));
            }

            linkDomain.getTags().add(rs.getString("tag"));
        }
        return linkDomain;
    }

    @Override
    public List<URI> getRegisteredLinks() {
        String sql = """
                SELECT link FROM links
                """;

        return jdbcTemplate.query(sql, (rs, rawNum) -> URI.create(rs.getString("link")));
    }

    @Override
    public void changeDateOfUpdate(URI link, OffsetDateTime newDate) {
        String sql = """
            UPDATE links
            SET updated_date_time = ?
            WHERE link = ?
            """;

        jdbcTemplate.update(sql, newDate, link.toString());
    }


    @Override
    public void addLink(long chatId, URI link, List<String> tags, OffsetDateTime dateOfLastUpdate) {
        String addLinkToLinksTableSql = """
                                    INSERT INTO links (link, updated_date_time)
                                    VALUES (?, ?)
                                """;
        String addListOfTagsToTagsTableSql = """
                                    INSERT INTO tags (link_id, chat_id, tag)
                                    VALUES (?, ?, ?)
                                """;

        String addSubscriptionToChatsLinksTable = """
                                        INSERT INTO links_chats (chat_id, link_id)
                                        VALUES (?, ?)
                                        """;

        jdbcTemplate.update(addLinkToLinksTableSql, link.toString(), dateOfLastUpdate);

        int linkId = geLinkId(link.toString());

        jdbcTemplate.update(addSubscriptionToChatsLinksTable, chatId, linkId);

        for(var tag : tags) {
            jdbcTemplate.update(addListOfTagsToTagsTableSql, linkId, chatId, tag);
        }
    }
}
