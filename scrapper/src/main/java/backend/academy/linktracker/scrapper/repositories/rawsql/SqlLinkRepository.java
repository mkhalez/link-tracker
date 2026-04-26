package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.dto.LinkBatch;
import backend.academy.linktracker.scrapper.dto.LinkWithUpdateDate;
import java.net.URI;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

@AllArgsConstructor
public class SqlLinkRepository implements LinkRepository {
    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @Override
    public List<LinkDomain> getLinksOfChat(long chatId) {
        String GET_LINKS_OF_CHAT_SQL = """
            SELECT l.id, l.link, l.updated_date_time, t.tag
            FROM links as l
            JOIN links_chats as lc ON lc.link_id = l.id
            LEFT JOIN tags as t ON l.id = t.link_id
            WHERE lc.chat_id = ?
            """;
        return jdbcTemplate.query(GET_LINKS_OF_CHAT_SQL, this::getListFromResultSet, chatId);
    }

    @Override
    public void removeLink(URI link) {
        String DELETE_LINKS_SQL = """
                            DELETE FROM links
                            WHERE link IN (?)
                            AND id NOT IN (SELECT link_id FROM links_chats)
                            """;
        jdbcTemplate.update(DELETE_LINKS_SQL, link.toString());
    }

    @Override
    public void removeLinks(List<LinkDomain> linkDomains) {
        String DELETE_LINKS_SQL = """
                            DELETE FROM links
                            WHERE link IN (?)
                            AND id NOT IN (SELECT link_id FROM links_chats)
                            """;
        BatchPreparedStatementSetter batchPreparedStatementSetter = new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                URI link = linkDomains.get(i).getLink();
                ps.setString(1, link.toString());
            }

            @Override
            public int getBatchSize() {
                return linkDomains.size();
            }
        };

        jdbcTemplate.batchUpdate(DELETE_LINKS_SQL, batchPreparedStatementSetter);
    }

    @Override
    public LinkBatch getLinks(int processIdentifier, int limit) {
        String GET_LINK_IDS = """
                            SELECT l.id
                            FROM links as l
                            WHERE l.id > ?
                            ORDER BY l.id
                            LIMIT ?
                        """;
        List<Long> linkIds =
                jdbcTemplate.query(GET_LINK_IDS, (rm, rawNum) -> rm.getLong("id"), processIdentifier, limit);

        if (linkIds.isEmpty()) {
            return new LinkBatch(processIdentifier, List.of());
        }

        long currentLastIdentifier = linkIds.getLast();
        String GET_LINKS_SQL = """
                            SELECT l.id, l.link, l.updated_date_time, t.tag
                            FROM links as l
                            LEFT JOIN tags as t ON l.id = t.link_id
                            WHERE l.id IN (:ids)
                            """;

        Map<String, Object> params = Map.of("ids", linkIds);
        List<LinkDomain> resultLinkDomain =
                namedParameterJdbcTemplate.query(GET_LINKS_SQL, params, this::getListFromResultSet);
        return new LinkBatch((int) currentLastIdentifier, resultLinkDomain);
    }

    @Override
    public LinkDomain getLinkInformation(URI link, long chatId) {
        String GET_ID_LINK_UPDATE_TIME_OF_LINK = """
                SELECT l.id, l.link, l.updated_date_time, t.tag
                FROM links as l
                JOIN links_chats as lc ON lc.link_id = l.id
                LEFT JOIN tags as t ON t.link_id = l.id
                WHERE l.link = ? AND lc.chat_id = ?
                """;

        return jdbcTemplate.query(
                GET_ID_LINK_UPDATE_TIME_OF_LINK, this::getLinkDomainFromResultSet, link.toString(), chatId);
    }

    @Override
    public void changeDateOfUpdate(List<LinkWithUpdateDate> linksWithUpdateDate) {
        String CHANGE_DATE_OF_UPDATED_DATE_TIME_OF_LINK = """
            UPDATE links
            SET updated_date_time = ?
            WHERE link = ?
            """;

        BatchPreparedStatementSetter batchPreparedStatementSetter = new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                OffsetDateTime newUpdateDate =
                        linksWithUpdateDate.get(i).dateOfLastUpdate().orElseThrow();
                String link = linksWithUpdateDate.get(i).link().toString();

                ps.setObject(1, newUpdateDate);
                ps.setString(2, link);
            }

            @Override
            public int getBatchSize() {
                return linksWithUpdateDate.size();
            }
        };

        jdbcTemplate.batchUpdate(CHANGE_DATE_OF_UPDATED_DATE_TIME_OF_LINK, batchPreparedStatementSetter);
    }

    @Override
    public void addLink(URI link, OffsetDateTime dateOfLastUpdate) {
        String addLinkToLinksTableSql = """
                                    INSERT INTO links (id, link, updated_date_time)
                                    VALUES (nextval('links_seq'), ?, ?)
                                    ON CONFLICT (link) DO NOTHING
                                """;
        jdbcTemplate.update(addLinkToLinksTableSql, link.toString(), dateOfLastUpdate);
    }

    private List<LinkDomain> getListFromResultSet(ResultSet rs) throws SQLException {
        Map<Integer, LinkDomain> map = new HashMap<>();

        while (rs.next()) {
            int id = rs.getInt("id");
            LinkDomain link = map.get(id);

            if (link == null) {
                link = new LinkDomain(
                        URI.create(rs.getString("link")),
                        new ArrayList<String>(),
                        rs.getObject("updated_date_time", OffsetDateTime.class),
                        id);
                map.put(id, link);
            }

            String tag = rs.getString("tag");
            if (tag != null) {
                link.getTags().add(tag);
            }
        }
        return map.values().stream().toList();
    }

    private LinkDomain getLinkDomainFromResultSet(ResultSet rs) throws SQLException {
        LinkDomain linkDomain = null;

        while (rs.next()) {

            if (linkDomain == null) {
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
}
