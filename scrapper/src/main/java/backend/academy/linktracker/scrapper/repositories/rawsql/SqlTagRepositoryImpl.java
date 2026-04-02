package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import java.net.URI;
import java.util.List;

@AllArgsConstructor
public class SqlTagRepositoryImpl implements TagRepository {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void addTags(List<String> tags, URI link, long chatId) {
        String addListOfTagsToTagsTableSql = """
                                    INSERT INTO tags (link_id, chat_id, tag)
                                    VALUES (?, ?, ?)
                                """;

        int linkId = geLinkId(link.toString());

        for(var tag : tags) {
            jdbcTemplate.update(addListOfTagsToTagsTableSql, linkId, chatId, tag);
        }
    }

    private int geLinkId(String link) {
        String GET_LINK_ID_SQL = """
                        SELECT id FROM links
                        WHERE link = ?
                    """;

        return jdbcTemplate.queryForObject(GET_LINK_ID_SQL, Integer.class, link);
    }

    @Override
    public void removeTagsOfLink(URI link) {
        int lindId = geLinkId(link.toString());
        String REMOVE_TAGS_OF_LINK_SQL = """
                                DELETE FROM tags
                                WHERE link_id = ?
                                """;

        jdbcTemplate.update(REMOVE_TAGS_OF_LINK_SQL, lindId);
    }

    @Override
    public void removeTagsOfChatLink(URI link, long chatId) {
        int lindId = geLinkId(link.toString());
        String REMOVE_TAGS_OF_CHAT_LINK_SQL = """
                                DELETE FROM tags
                                WHERE link_id = ? AND chat_id = ?
                                """;

        jdbcTemplate.update(REMOVE_TAGS_OF_CHAT_LINK_SQL, lindId, chatId);
    }
}
