--liquibase formatted sql
--changeset mkh_alez:init-sequences-of-notification-table

CREATE SEQUENCE notification_events_seq
START WITH 1
INCREMENT BY 25
CACHE 10;
