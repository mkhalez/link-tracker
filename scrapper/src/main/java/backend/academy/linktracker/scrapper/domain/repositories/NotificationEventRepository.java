package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import java.time.OffsetDateTime;
import java.util.List;

public interface NotificationEventRepository {
    void saveEvent(byte[] payload, String link, String messageType);

    List<NotificationEventEntity> getEvents(int limit, OffsetDateTime nextAttemptAt, String status);

    void deleteEvents(long id);

    void changeEvent(long id, OffsetDateTime nextAttemptAt, int attemptCount);

    void changeStatusOfEvents(Long id, String status);
}
