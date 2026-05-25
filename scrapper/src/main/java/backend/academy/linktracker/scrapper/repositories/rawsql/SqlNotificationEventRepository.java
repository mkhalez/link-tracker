package backend.academy.linktracker.scrapper.repositories.rawsql;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.domain.repositories.NotificationEventRepository;
import backend.academy.linktracker.scrapper.properties.NotificationEventProperties;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;

@RequiredArgsConstructor
public class SqlNotificationEventRepository implements NotificationEventRepository {
    private final NotificationEventProperties notificationEventProperties;
    private final JdbcTemplate jdbcTemplate;

    private static final int START_ATTEMPT = 0;
    private static final int FIRST_PAGE = 1;

    @Override
    public void saveEvent(byte[] payload, String link, String messageType) {
        String ADD_EVENT_SQL = """
                            INSERT INTO notification_events (
                            id, attempt_count, next_attempt_at, payload, status, message_type, link)
                            VALUES (nextval('notification_events_seq'), ?, ?, ?, ?, ?, ?)
                            """;

        jdbcTemplate.update(
                ADD_EVENT_SQL,
                START_ATTEMPT,
                OffsetDateTime.now(),
                payload,
                notificationEventProperties.getPendingStatus(),
                messageType,
                link);
    }

    @Override
    public List<NotificationEventEntity> getEvents(int limit, OffsetDateTime nextAttemptAt, String status) {
        String GET_EVENTS_SQL = """
                                SELECT e.id, e.attempt_count, e.next_attempt_at, e.payload,
                                e.status, e.message_type, e.link
                                FROM notification_events as e
                                WHERE e.next_attempt_at <= ?
                                AND e.status = ?
                                LIMIT ?
                                FOR UPDATE
                                """;

        return jdbcTemplate.query(
                GET_EVENTS_SQL,
                (rs, num) -> new NotificationEventEntity(
                        rs.getLong("id"),
                        rs.getInt("attempt_count"),
                        rs.getObject("next_attempt_at", OffsetDateTime.class),
                        rs.getBytes("payload"),
                        rs.getString("status"),
                        rs.getString("message_type"),
                        rs.getString("link")));
    }

    @Override
    public void deleteEvents(long id) {
        String DELETE_EVENT_SQL = """
                                    DELETE FROM notification_events
                                    WHERE id = ?
                                """;

        jdbcTemplate.update(DELETE_EVENT_SQL, id);
    }

    @Override
    public void changeEvent(long id, OffsetDateTime nextAttemptAt, int attemptCount) {
        String UPDATE_EVENT_SQL = """
                                UPDATE notification_events
                                SET nextAttemptAt = ?, attemptCount = ?
                                WHERE id = ?
                                """;

        jdbcTemplate.update(UPDATE_EVENT_SQL, nextAttemptAt, attemptCount, id);
    }

    @Override
    public void changeStatusOfEvents(Long id, String status) {
        String UPDATE_EVENT_SQL = """
                                UPDATE notification_events
                                SET status = ?
                                WHERE id = ?
                                """;

        jdbcTemplate.update(UPDATE_EVENT_SQL, status, id);
    }
}
