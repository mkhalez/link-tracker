package backend.academy.linktracker.scrapper.event.sending;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;

public interface EventSender {
    void send(NotificationEventEntity notificationEventEntity);
}
