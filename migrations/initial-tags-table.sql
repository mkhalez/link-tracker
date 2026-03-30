--liquibase formatted sql
--changeset mkh_alez:init_tags_table
CREATE TABLE tags
(
    tag_id  INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    link_id INT,
    chat_id BIGINT,
    tag     TEXT NOT NULL,

    FOREIGN KEY (link_id) REFERENCES links (id) ON DELETE CASCADE,
    FOREIGN KEY (chat_id) REFERENCES chats (chat_id) ON DELETE CASCADE
);
