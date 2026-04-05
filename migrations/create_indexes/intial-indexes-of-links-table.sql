--liquibase formatted sql
--changeset mkh_alez:init-indexes-of-links-table

CREATE INDEX links_link_index ON links (link);
