package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import jakarta.persistence.LockModeType;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface JpaNotificationEventRepository extends JpaRepository<NotificationEventEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<NotificationEventEntity> findAllByStatusAndNextAttemptAtLessThanEqual(
            String status, OffsetDateTime nextAttemptAt, Pageable page);
}
