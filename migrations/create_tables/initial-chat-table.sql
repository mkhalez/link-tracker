--liquibase formatted sql
--changeset mkh_alez:init_chats_table
CREATE TABLE chats
(
    chat_id BIGINT PRIMARY KEY
);
