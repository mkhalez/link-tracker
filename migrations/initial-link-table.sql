--liquibase formatted sql
--changeset mkh_alez:init_links_table
CREATE TABLE links (
                       id INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
                       link TEXT NOT NULL CONSTRAINT unique_link_url UNIQUE,
                       updated_date_time TIMESTAMP WITH TIME ZONE NOT NULL
);
