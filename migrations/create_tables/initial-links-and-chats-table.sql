--liquibase formatted sql
--changeset mkh_alez:init_links_chats_table
CREATE TABLE links_chats (
    id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    chat_id BIGINT,
    link_id INT,

    FOREIGN KEY (chat_id) REFERENCES chats (chat_id),
    FOREIGN KEY (link_id) REFERENCES links (id)
);
