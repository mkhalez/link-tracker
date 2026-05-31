package backend.academy.linktracker.scrapper.domain.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notification_events")
@AllArgsConstructor
@Setter
@Getter
@NoArgsConstructor
public class NotificationEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notificationEventGenerator")
    @SequenceGenerator(
            name = "notificationEventGenerator",
            sequenceName = "notification_events_seq",
            allocationSize = 25)
    private Long id;

    private Integer attemptCount;

    private OffsetDateTime nextAttemptAt;

    private byte[] payload;

    private String status;

    private String messageType;

    private String link;
}
