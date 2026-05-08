--liquibase formatted sql
--changeset mkh_alez:init_indexes_of_chats_table

CREATE INDEX links_chats_chat_id_index ON links_chats(chat_id);
CREATE INDEX links_chats_link_id_index ON links_chats(link_id);
