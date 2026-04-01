package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.models.ChatDomain;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.net.URI;
import java.util.List;

public class SqlChatRepositoryImpl implements ChatRepository {
    private final JdbcTemplate jdbcTemplate;

    public SqlChatRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void registerChat(long chatId) {
        jdbcTemplate.update("INSERT INTO chats (chat_id) VALUES (?)", chatId);
    }

    @Override
    public void removeChat(long chatId) {
        jdbcTemplate.update("DELETE FROM chats WHERE chat_id = ?", chatId);
    }

    @Override
    public boolean containsChat(long chatId) {
        return jdbcTemplate.queryForObject(
            "SELECT EXISTS (SELECT 1 FROM chats WHERE chat_id = ?)",
            Boolean.class,
            chatId);
    }

    @Override
    public List<ChatDomain> getRegisteredChats() {
         return jdbcTemplate.query(
             "SELCT chat_id FROM chats",
             (rs, rawNum) -> new ChatDomain(rs.getLong("chat_id"))
         );
    }

    @Override
    public List<Long> getChatsOfLink(URI link) {
        String sql = """
                    SELECT lc.chat_id
                    FROM links_chats as lc
                    JOIN links as l ON lc.link_id = l.id
                    WHERE l.link = ?
                    """;

        return jdbcTemplate.query(sql, (rs, rawNum) -> rs.getLong("chat_id"), link.toString());
    }
}
