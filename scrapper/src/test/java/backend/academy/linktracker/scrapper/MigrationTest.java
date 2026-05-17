package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
public class MigrationTest {
    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Test
    void checkTablesName() {
        String GET_TABLES_NAME = """
            SELECT table_name
            FROM information_schema.tables
            WHERE table_schema='public'
            """;
        Set<String> resultTablesName = Set.of(
                "databasechangelog",
                "databasechangeloglock",
                "chats",
                "tags",
                "links",
                "links_chats",
                "notification_events");

        Set<String> tablesName = jdbcTemplate.query(GET_TABLES_NAME, (rw, num) -> rw.getString("table_name")).stream()
                .collect(Collectors.toSet());

        assertThat(tablesName).isEqualTo(resultTablesName);
    }

    @Test
    void checkSequencesName() {
        String GET_SEQUENCES_NAME = """
            SELECT sequence_name
            FROM information_schema.sequences
            """;
        Set<String> resultSequencesName = Set.of("links_seq", "links_chats_seq", "tags_seq", "notification_events_seq");

        Set<String> sequencesName =
                jdbcTemplate.query(GET_SEQUENCES_NAME, (rw, num) -> rw.getString("sequence_name")).stream()
                        .collect(Collectors.toSet());

        assertThat(sequencesName).isEqualTo(resultSequencesName);
    }

    @Test
    void checkIndexesName() {
        String GET_INDEXES_NAME = """
            SELECT indexname
            FROM pg_indexes
            WHERE schemaname = 'public'
            """;
        Set<String> resultIndexesName = Set.of(
                "databasechangeloglock_pkey",
                "chats_pkey",
                "links_chats_pkey",
                "tags_pkey",
                "links_chats_chat_id_index",
                "links_chats_link_id_index",
                "tags_tag_index",
                "tags_link_chat_id_index",
                "unique_link_url",
                "links_pkey",
                "notification_events_pkey",
                "status_notification_events",
                "create_at_notification_events");

        Set<String> indexesName = jdbcTemplate.query(GET_INDEXES_NAME, (rw, num) -> rw.getString("indexname")).stream()
                .collect(Collectors.toSet());

        assertThat(indexesName).isEqualTo(resultIndexesName);
    }

    @Test
    void checkColumNamesOfChatsTable() {
        String GET_COLUMN_NAME = """
            SELECT column_name
            FROM information_schema.columns
            WHERE table_name = 'chats'
            """;
        Set<String> resultIndexesName = Set.of("chat_id");

        Set<String> indexesName = jdbcTemplate.query(GET_COLUMN_NAME, (rw, num) -> rw.getString("column_name")).stream()
                .collect(Collectors.toSet());

        assertThat(indexesName).isEqualTo(resultIndexesName);
    }

    @Test
    void checkColumNamesOfLinksTable() {
        String GET_COLUMN_NAME = """
            SELECT column_name
            FROM information_schema.columns
            WHERE table_name = 'links'
            """;
        Set<String> resultIndexesName = Set.of("id", "link", "updated_date_time");

        Set<String> indexesName = jdbcTemplate.query(GET_COLUMN_NAME, (rw, num) -> rw.getString("column_name")).stream()
                .collect(Collectors.toSet());

        assertThat(indexesName).isEqualTo(resultIndexesName);
    }

    @Test
    void checkColumNamesOfLinksAndChatsTable() {
        String GET_COLUMN_NAME = """
            SELECT column_name
            FROM information_schema.columns
            WHERE table_name = 'links_chats'
            """;
        Set<String> resultIndexesName = Set.of("id", "chat_id", "link_id");

        Set<String> indexesName = jdbcTemplate.query(GET_COLUMN_NAME, (rw, num) -> rw.getString("column_name")).stream()
                .collect(Collectors.toSet());

        assertThat(indexesName).isEqualTo(resultIndexesName);
    }

    @Test
    void checkColumNamesOfTagsTable() {
        String GET_COLUMN_NAME = """
            SELECT column_name
            FROM information_schema.columns
            WHERE table_name = 'tags'
            """;
        Set<String> resultIndexesName = Set.of("tag_id", "chat_id", "link_id", "tag");

        Set<String> indexesName = jdbcTemplate.query(GET_COLUMN_NAME, (rw, num) -> rw.getString("column_name")).stream()
                .collect(Collectors.toSet());

        assertThat(indexesName).isEqualTo(resultIndexesName);
    }
}
