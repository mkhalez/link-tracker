--liquibase formatted sql
--changeset mkh_alez:init_indexes_of_tags_table

CREATE INDEX tags_tag_index ON tags(tag);
CREATE INDEX tags_link_chat_id_index ON tags(chat_id, link_id);
