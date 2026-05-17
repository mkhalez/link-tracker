package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.OffsetDateTime;
import java.util.List;

public interface JpaNotificationEventRepository extends JpaRepository<NotificationEventEntity, Long> {
    List<NotificationEventEntity> findAllByStatusAndNextAttemptAtLessThanEqual(String status,
                                                                               OffsetDateTime nextAttemptAt,
                                                                               Pageable page);
}
