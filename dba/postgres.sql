-- schema.sql  (wrap in a transaction if you like)
BEGIN;

drop table if exists game_clue cascade;
drop table if exists game_player cascade;
drop table if exists scene cascade;
drop table if exists game_session cascade;
drop table if exists clue cascade;
drop table if exists character cascade;
drop table if exists story cascade;
drop table if exists users cascade;

create table users (
                       id serial primary key,
                       is_admin boolean default false,
                       username text not null unique,
                       password text not null,
                       email text not null unique
);

create table story (
                       id serial primary key,
                       title text not null,
                       description text,
                       setting text,
                       weather_location text,
                       creator_id int not null references users(id)
);

create table character (
                           id serial primary key,
                           story_id int not null references story(id) on delete cascade,
                           picture_url text,
                           name text not null,
                           bio text,
                           role varchar(50),
                           is_guilty boolean default false
);

create table clue (
                      id serial primary key,
                      story_id int not null references story(id) on delete cascade,
                      image_url text,
                      title text not null,
                      description text,
                      location_found text,
                      is_found boolean default false
);

create table scene (
                       id serial primary key,
                       story_id int not null references story(id) on delete cascade,
                       title text,
                       description text,
                       image_url text,
                       display_order int,
                       is_active boolean default false,
                       started_at timestamp,
                       ended_at timestamp
);

create table game_session (
                              id serial primary key,
                              join_code varchar(8) not null unique,
                              story_id int not null references story(id) on delete cascade,
                              active_scene_id int references scene(id) on delete set null,
                              weather_dialogue text
);

create table game_clue (
                            id serial primary key,
                            game_id int not null references game_session(id) on delete cascade,
                            clue_id int not null references clue(id) on delete cascade,
                            constraint uq_game_clue_game_clue unique (game_id, clue_id)
);

create table game_player (
                             id serial primary key,
                             game_id int not null references game_session(id) on delete cascade,
                             character_id int not null references character(id) on delete cascade,
                             notes text not null default '',
                             constraint uq_game_player_game_character unique (game_id, character_id)
);

COMMIT;
