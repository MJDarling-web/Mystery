BEGIN;

CREATE TABLE game_session (
    id serial PRIMARY KEY,
    join_code varchar(8) NOT NULL UNIQUE,
    story_id int NOT NULL REFERENCES story(id) ON DELETE CASCADE,
    active_scene_id int REFERENCES scene(id) ON DELETE SET NULL
);

COMMIT;
