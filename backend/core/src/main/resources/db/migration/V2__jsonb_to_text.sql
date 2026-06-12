ALTER TABLE matches ALTER COLUMN status_raw TYPE TEXT;
ALTER TABLE matches ALTER COLUMN info_box TYPE TEXT;
ALTER TABLE match_events ALTER COLUMN raw_event TYPE TEXT;
ALTER TABLE player_match_stats ALTER COLUMN stats TYPE TEXT;
ALTER TABLE player_match_stats ALTER COLUMN shotmap TYPE TEXT;
ALTER TABLE shotmap ALTER COLUMN on_goal_shot TYPE TEXT;
