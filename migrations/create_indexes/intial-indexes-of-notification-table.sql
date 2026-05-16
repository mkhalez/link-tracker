--liquibase formatted sql
--changeset mkh_alez:init_indexes_of_tags_table

CREATE INDEX create_at_notification_events ON notification_events(next_attempt_at);
CREATE INDEX create_at_notification_events ON notification_events(status);
