--liquibase formatted sql
--changeset mkh_alez:init-indexes-of-links-table

CREATE SEQUENCE links_chats_seq
START WITH 1
INCREMENT BY 25
CACHE 10;
