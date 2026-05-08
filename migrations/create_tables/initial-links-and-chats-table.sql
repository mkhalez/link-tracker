--liquibase formatted sql
--changeset mkh_alez:init_links_chats_table
CREATE TABLE links_chats (
    id INT PRIMARY KEY DEFAULT nextval('links_chats_seq'),
    chat_id BIGINT,
    link_id INT,

    FOREIGN KEY (chat_id) REFERENCES chats (chat_id) ON DELETE CASCADE,
    FOREIGN KEY (link_id) REFERENCES links (id)
);
