--liquibase formatted sql
--changeset mkh_alez:init-sequences-of-links-table

CREATE SEQUENCE tags_seq
START WITH 1
INCREMENT BY 25
CACHE 10;
