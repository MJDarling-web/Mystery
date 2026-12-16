BEGIN;

CREATE TABLE game_player (
    id serial PRIMARY KEY,
    game_id int NOT NULL REFERENCES game_session(id) ON DELETE CASCADE,
    character_id int NOT NULL REFERENCES character(id) ON DELETE CASCADE,
    notes text NOT NULL DEFAULT '',
    CONSTRAINT uq_game_player_game_character UNIQUE (game_id, character_id)
);

COMMIT;
