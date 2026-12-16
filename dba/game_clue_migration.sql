BEGIN;

CREATE TABLE game_clue (
    id serial PRIMARY KEY,
    game_id int NOT NULL REFERENCES game_session(id) ON DELETE CASCADE,
    clue_id int NOT NULL REFERENCES clue(id) ON DELETE CASCADE,
    CONSTRAINT uq_game_clue_game_clue UNIQUE (game_id, clue_id)
);

COMMIT;
