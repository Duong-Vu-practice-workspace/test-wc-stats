CREATE TABLE IF NOT EXISTS teams (
    id BIGINT PRIMARY KEY,
    name VARCHAR(255),
    short_name VARCHAR(255),
    country_code VARCHAR(10),
    page_url VARCHAR(500),
    logo_url VARCHAR(500),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE TABLE IF NOT EXISTS standings (
    id BIGSERIAL PRIMARY KEY,
    group_name VARCHAR(50) NOT NULL,
    team_id BIGINT NOT NULL,
    team_name VARCHAR(255),
    team_short_name VARCHAR(100),
    played INTEGER,
    wins INTEGER,
    draws INTEGER,
    losses INTEGER,
    goal_diff INTEGER,
    points INTEGER,
    position INTEGER,
    scores_str VARCHAR(50),
    qual_color VARCHAR(20),
    home_played INTEGER,
    home_wins INTEGER,
    home_draws INTEGER,
    home_losses INTEGER,
    home_goals_scored INTEGER,
    home_points INTEGER,
    home_position INTEGER,
    away_played INTEGER,
    away_wins INTEGER,
    away_draws INTEGER,
    away_losses INTEGER,
    away_goals_scored INTEGER,
    away_points INTEGER,
    away_position INTEGER,
    xg DOUBLE PRECISION,
    xg_conceded DOUBLE PRECISION,
    expected_points DOUBLE PRECISION,
    xg_diff DOUBLE PRECISION,
    x_position INTEGER,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_standings_group_team ON standings(group_name, team_id);

CREATE TABLE IF NOT EXISTS matches (
    id BIGINT PRIMARY KEY,
    home_team_id INTEGER,
    home_team_name VARCHAR(255),
    home_score INTEGER,
    away_team_id INTEGER,
    away_team_name VARCHAR(255),
    away_score INTEGER,
    home_score_half_time INTEGER,
    away_score_half_time INTEGER,
    group_name VARCHAR(50),
    round VARCHAR(50),
    round_name VARCHAR(100),
    stage VARCHAR(100),
    utc_time TIMESTAMP WITH TIME ZONE,
    started BOOLEAN,
    finished BOOLEAN,
    cancelled BOOLEAN,
    awarded BOOLEAN,
    status_short VARCHAR(100),
    status_long VARCHAR(255),
    status_raw JSONB,
    info_box JSONB,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_matches_utc_time ON matches(utc_time);
CREATE INDEX idx_matches_finished ON matches(finished);
CREATE INDEX idx_matches_started ON matches(started);

CREATE TABLE IF NOT EXISTS match_events (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL,
    type VARCHAR(50),
    time INTEGER,
    overload_time INTEGER,
    time_str VARCHAR(20),
    is_home BOOLEAN,
    home_score INTEGER,
    away_score INTEGER,
    player_id BIGINT,
    player_name VARCHAR(255),
    player_profile_url VARCHAR(500),
    card_type VARCHAR(20),
    card_description VARCHAR(255),
    assist_player_id BIGINT,
    assist_player_name VARCHAR(255),
    goals_str VARCHAR(100),
    raw_event JSONB,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_match_events_match_id ON match_events(match_id);

CREATE TABLE IF NOT EXISTS match_stats (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL,
    stat_key VARCHAR(100),
    title VARCHAR(255),
    home_value VARCHAR(100),
    away_value VARCHAR(100),
    home_total INTEGER,
    away_total INTEGER,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_match_stats_match_id ON match_stats(match_id);

CREATE TABLE IF NOT EXISTS player_match_stats (
    id BIGSERIAL PRIMARY KEY,
    match_id BIGINT NOT NULL,
    player_id BIGINT NOT NULL,
    player_name VARCHAR(255),
    team_id INTEGER,
    team_name VARCHAR(255),
    is_goalkeeper BOOLEAN,
    shirt_number VARCHAR(10),
    position_id INTEGER,
    stats JSONB,
    shotmap JSONB,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_player_match_stats_match_id ON player_match_stats(match_id);

CREATE TABLE IF NOT EXISTS season_player_stats (
    id BIGSERIAL PRIMARY KEY,
    stat_name VARCHAR(100) NOT NULL,
    player_id BIGINT NOT NULL,
    player_name VARCHAR(255),
    country_code VARCHAR(10),
    team_id INTEGER,
    team_name VARCHAR(255),
    rank INTEGER,
    value DOUBLE PRECISION,
    format VARCHAR(50),
    fractions INTEGER,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_season_player_stats_stat_name ON season_player_stats(stat_name);

CREATE TABLE IF NOT EXISTS season_team_stats (
    id BIGSERIAL PRIMARY KEY,
    stat_name VARCHAR(100) NOT NULL,
    team_id INTEGER NOT NULL,
    team_name VARCHAR(255),
    country_code VARCHAR(10),
    rank INTEGER,
    value DOUBLE PRECISION,
    format VARCHAR(50),
    fractions INTEGER,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_season_team_stats_stat_name ON season_team_stats(stat_name);

CREATE TABLE IF NOT EXISTS shotmap (
    event_id BIGINT PRIMARY KEY,
    match_id BIGINT NOT NULL,
    event_type VARCHAR(50),
    team_id INTEGER,
    player_id INTEGER,
    player_name VARCHAR(255),
    x DOUBLE PRECISION,
    y DOUBLE PRECISION,
    min INTEGER,
    min_added INTEGER,
    is_blocked BOOLEAN,
    is_on_target BOOLEAN,
    blocked_x DOUBLE PRECISION,
    blocked_y DOUBLE PRECISION,
    goal_crossed_y DOUBLE PRECISION,
    goal_crossed_z DOUBLE PRECISION,
    expected_goals DOUBLE PRECISION,
    expected_goals_on_target DOUBLE PRECISION,
    shot_type VARCHAR(50),
    situation VARCHAR(50),
    period VARCHAR(50),
    is_own_goal BOOLEAN,
    is_saved_off_line BOOLEAN,
    is_from_inside_box BOOLEAN,
    keeper_id BIGINT,
    team_color VARCHAR(20),
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    full_name VARCHAR(255),
    on_goal_shot JSONB,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_shotmap_match_id ON shotmap(match_id);
