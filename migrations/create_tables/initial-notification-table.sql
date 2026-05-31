--liquibase formatted sql
--changeset mkh_alez:init_notification_table

CREATE TABLE notification_events(
    id INT PRIMARY KEY DEFAULT nextval('notification_events_seq'),
    attempt_count INT NOT NULL,
    next_attempt_at TIMESTAMP WITH TIME ZONE NOT NULL,
    payload BYTEA NOT NULL,
    status TEXT NOT NULL,
    message_type TEXT NOT NULL,
    link TEXT NOT NULL
);
