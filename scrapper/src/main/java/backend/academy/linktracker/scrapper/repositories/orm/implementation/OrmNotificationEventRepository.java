package backend.academy.linktracker.scrapper.repositories.orm.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.domain.repositories.NotificationEventRepository;
import backend.academy.linktracker.scrapper.properties.NotificationEventProperties;
import backend.academy.linktracker.scrapper.repositories.orm.JpaNotificationEventRepository;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@RequiredArgsConstructor
public class OrmNotificationEventRepository implements NotificationEventRepository {
    private final NotificationEventProperties notificationEventProperties;
    private final JpaNotificationEventRepository jpaNotificationEventRepository;

    private static final int START_ATTEMPT = 0;
    private static final int FIRST_PAGE = 0;

    @Override
    public void saveEvent(byte[] payload, String link, String messageType) {
        var entity = new NotificationEventEntity(
                null,
                START_ATTEMPT,
                OffsetDateTime.now(),
                payload,
                notificationEventProperties.getPendingStatus(),
                messageType,
                link);

        jpaNotificationEventRepository.save(entity);
    }

    @Override
    public List<NotificationEventEntity> getEvents(int limit, OffsetDateTime nextAttemptAt, String status) {
        Pageable page = PageRequest.of(FIRST_PAGE, limit, Sort.by("nextAttemptAt"));

        return jpaNotificationEventRepository.findAllByStatusAndNextAttemptAtLessThanEqual(status, nextAttemptAt, page);
    }

    @Override
    public void deleteEvents(long id) {
        jpaNotificationEventRepository.deleteById(id);
    }

    @Override
    public void changeEvent(long id, OffsetDateTime nextAttemptAt, int attemptCount) {
        var entity = jpaNotificationEventRepository.findById(id).orElseThrow();

        entity.setNextAttemptAt(nextAttemptAt);
        entity.setAttemptCount(attemptCount);

        jpaNotificationEventRepository.save(entity);
    }

    @Override
    public void changeStatusOfEvents(Long id, String status) {
        var entity = jpaNotificationEventRepository.findById(id).orElseThrow();

        entity.setStatus(status);
    }
}
