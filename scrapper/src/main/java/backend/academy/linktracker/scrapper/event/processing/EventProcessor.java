package backend.academy.linktracker.scrapper.event.processing;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;

public interface EventProcessor {
    void sendEvent(NotificationEventEntity notificationEvent);
}
