BEGIN;

ALTER TABLE story ADD COLUMN IF NOT EXISTS weather_location text;
ALTER TABLE game_session ADD COLUMN IF NOT EXISTS weather_dialogue text;

COMMIT;
