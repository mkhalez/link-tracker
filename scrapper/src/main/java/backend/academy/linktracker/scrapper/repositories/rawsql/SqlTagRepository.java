package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import java.net.URI;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

@AllArgsConstructor
public class SqlTagRepository implements TagRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void addTags(List<String> tags, URI link, long chatId) {
        String addListOfTagsToTagsTableSql = """
                                    INSERT INTO tags (tag_id, link_id, chat_id, tag)
                                    VALUES (nextval('tags_seq'), ?, ?, ?)
                                """;

        int linkId = geLinkId(link.toString());

        BatchPreparedStatementSetter batchPreparedStatementSetter = new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                String tag = tags.get(i);
                ps.setInt(1, linkId);
                ps.setLong(2, chatId);
                ps.setString(3, tag);
            }

            @Override
            public int getBatchSize() {
                return tags.size();
            }
        };

        jdbcTemplate.batchUpdate(addListOfTagsToTagsTableSql, batchPreparedStatementSetter);
    }

    private int geLinkId(String link) {
        String GET_LINK_ID_SQL = """
                        SELECT id FROM links
                        WHERE link = ?
                    """;

        return jdbcTemplate.queryForObject(GET_LINK_ID_SQL, Integer.class, link);
    }

    @Override
    public void removeTagsOfChatLink(URI link, long chatId) {
        int linkId = geLinkId(link.toString());
        String REMOVE_TAGS_OF_CHAT_LINK_SQL = """
                                DELETE FROM tags
                                WHERE link_id = ? AND chat_id = ?
                                """;

        jdbcTemplate.update(REMOVE_TAGS_OF_CHAT_LINK_SQL, linkId, chatId);
    }

    @Override
    public void removeTagsOfChatLinks(List<LinkDomain> links, long chatId) {
        String REMOVE_TAGS_OF_CHAT_LINK_SQL = """
                                DELETE FROM tags
                                WHERE link_id = ? AND chat_id = ?
                                """;

        BatchPreparedStatementSetter batchPreparedStatementSetter = new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                URI link = links.get(i).getLink();
                int linkId = geLinkId(link.toString());
                ps.setInt(1, linkId);
                ps.setLong(2, chatId);
            }

            @Override
            public int getBatchSize() {
                return links.size();
            }
        };

        jdbcTemplate.batchUpdate(REMOVE_TAGS_OF_CHAT_LINK_SQL, batchPreparedStatementSetter);
    }
}
