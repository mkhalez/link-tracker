package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import lombok.AllArgsConstructor;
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

@AllArgsConstructor
public class SqlLinkRepositoryImpl implements LinkRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public List<LinkDomain> getLinksOfChat(long chatId) {
        String GET_LINKS_OF_CHAT_SQL = """
            SELECT l.id, l.link, l.updated_date_time, t.tag
            FROM links as l
            JOIN links_chats as lc ON lc.link_id = l.id
            LEFT JOIN tags as t ON l.id = t.link_id
            WHERE lc.chat_id = ?
            """;
        return jdbcTemplate.query(GET_LINKS_OF_CHAT_SQL, this::getListFromResultSet,chatId);
    }

    @Override
    public void removeLink(URI link) {
        String DELETE_LINKS_SQL = "DELETE FROM links WHERE link = ?";
        jdbcTemplate.update(DELETE_LINKS_SQL, link.toString());
    }

    @Override
    public boolean containsLink(URI link) {
        String CHECK_EXISTING_LINK = """
                                SELECT EXISTS(
                                SELECT 1 FROM links
                                WHERE link = ?)
                                """;
        return jdbcTemplate.queryForObject(CHECK_EXISTING_LINK, Boolean.class, link.toString());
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

        return jdbcTemplate.query(GET_ID_LINK_UPDATE_TIME_OF_LINK, this::getLinkDomainFromResultSet, link.toString(), chatId);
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
        String GET_LINKS = "SELECT link FROM links";

        return jdbcTemplate.query(GET_LINKS, (rs, rawNum) -> URI.create(rs.getString("link")));
    }

    @Override
    public void changeDateOfUpdate(URI link, OffsetDateTime newDate) {
        String CHANGE_DATE_OF_UPDATED_DATE_TIME_OF_LINK = """
            UPDATE links
            SET updated_date_time = ?
            WHERE link = ?
            """;

        jdbcTemplate.update(CHANGE_DATE_OF_UPDATED_DATE_TIME_OF_LINK, newDate, link.toString());
    }

    @Override
    public void addLink(URI link, OffsetDateTime dateOfLastUpdate) {
        String addLinkToLinksTableSql = """
                                    INSERT INTO links (link, updated_date_time)
                                    VALUES (?, ?)
                                """;
        jdbcTemplate.update(addLinkToLinksTableSql, link.toString(), dateOfLastUpdate);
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

}
