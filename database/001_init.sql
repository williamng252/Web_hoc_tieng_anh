-- DB-01: PostgreSQL baseline for the CORE-01 domain contract.
-- Apply once to an empty database with psql -v ON_ERROR_STOP=1 -1 -f.
-- The application supplies UUIDs. Segment timestamps are stored as milliseconds.

CREATE TABLE users (
    id UUID PRIMARY KEY,
    full_name TEXT NOT NULL,
    email TEXT NOT NULL,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'USER',
    coins INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT users_role_ck CHECK (role IN ('USER', 'ADMIN')),
    CONSTRAINT users_coins_ck CHECK (coins >= 0)
);

CREATE UNIQUE INDEX users_email_ci_uq ON users (lower(email));

CREATE TABLE lessons (
    id UUID PRIMARY KEY,
    created_by UUID NOT NULL,
    title TEXT NOT NULL,
    youtube_url TEXT NOT NULL,
    duration_seconds INTEGER NOT NULL,
    topic TEXT NOT NULL,
    level TEXT NOT NULL,
    subtitle_file_name TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT lessons_creator_fk FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT lessons_duration_ck CHECK (duration_seconds > 0)
);

CREATE TABLE listening_segments (
    id UUID PRIMARY KEY,
    lesson_id UUID NOT NULL,
    position INTEGER NOT NULL,
    start_ms BIGINT NOT NULL,
    end_ms BIGINT NOT NULL,
    transcript TEXT NOT NULL,
    CONSTRAINT segments_lesson_fk FOREIGN KEY (lesson_id) REFERENCES lessons (id) ON DELETE CASCADE,
    CONSTRAINT segments_lesson_position_uq UNIQUE (lesson_id, position),
    CONSTRAINT segments_id_lesson_uq UNIQUE (id, lesson_id),
    CONSTRAINT segments_position_ck CHECK (position >= 0),
    CONSTRAINT segments_time_range_ck CHECK (start_ms >= 0 AND end_ms > start_ms)
);

CREATE TABLE listening_attempts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    lesson_id UUID NOT NULL,
    started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    current_segment_index INTEGER NOT NULL DEFAULT 0,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    correct_word_count INTEGER NOT NULL DEFAULT 0,
    total_word_count INTEGER NOT NULL DEFAULT 0,
    study_seconds BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT attempts_user_fk FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT attempts_lesson_fk FOREIGN KEY (lesson_id) REFERENCES lessons (id),
    CONSTRAINT attempts_id_lesson_uq UNIQUE (id, lesson_id),
    CONSTRAINT attempts_segment_index_ck CHECK (current_segment_index >= 0),
    CONSTRAINT attempts_word_counts_ck CHECK (
        correct_word_count >= 0 AND total_word_count >= correct_word_count
    ),
    CONSTRAINT attempts_study_seconds_ck CHECK (study_seconds >= 0)
);

-- Both foreign keys share lesson_id, so an answer cannot cross lesson boundaries.
CREATE TABLE attempt_answers (
    attempt_id UUID NOT NULL,
    segment_id UUID NOT NULL,
    lesson_id UUID NOT NULL,
    answer_text TEXT NOT NULL,
    correct_word_count INTEGER NOT NULL,
    total_word_count INTEGER NOT NULL,
    is_correct BOOLEAN NOT NULL,
    CONSTRAINT attempt_answers_pk PRIMARY KEY (attempt_id, segment_id),
    CONSTRAINT answers_attempt_lesson_fk FOREIGN KEY (attempt_id, lesson_id)
        REFERENCES listening_attempts (id, lesson_id),
    CONSTRAINT answers_segment_lesson_fk FOREIGN KEY (segment_id, lesson_id)
        REFERENCES listening_segments (id, lesson_id),
    CONSTRAINT answers_word_counts_ck CHECK (
        correct_word_count >= 0 AND total_word_count >= correct_word_count
        AND (NOT is_correct OR correct_word_count = total_word_count)
    )
);

CREATE TABLE vocabulary_cards (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    word TEXT NOT NULL,
    meaning TEXT NOT NULL,
    example_sentence TEXT,
    review_level INTEGER NOT NULL DEFAULT 0,
    next_review_date DATE,
    CONSTRAINT vocabulary_cards_user_fk FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT vocabulary_cards_review_level_ck CHECK (review_level >= 0)
);

CREATE TABLE pets (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL UNIQUE,
    name TEXT NOT NULL,
    level INTEGER NOT NULL DEFAULT 1,
    xp INTEGER NOT NULL DEFAULT 0,
    evolution_stage INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT pets_user_fk FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT pets_level_ck CHECK (level >= 1),
    CONSTRAINT pets_xp_ck CHECK (xp >= 0),
    CONSTRAINT pets_evolution_stage_ck CHECK (evolution_stage >= 0)
);

CREATE TABLE study_streaks (
    user_id UUID PRIMARY KEY,
    current_streak INTEGER NOT NULL DEFAULT 0,
    longest_streak INTEGER NOT NULL DEFAULT 0,
    shield_count INTEGER NOT NULL DEFAULT 0,
    days_toward_next_shield INTEGER NOT NULL DEFAULT 0,
    last_study_date DATE,
    last_processed_date DATE,
    CONSTRAINT study_streaks_user_fk FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT study_streaks_counts_ck CHECK (
        current_streak >= 0 AND longest_streak >= current_streak
    ),
    CONSTRAINT study_streaks_shield_count_ck CHECK (shield_count BETWEEN 0 AND 2),
    CONSTRAINT study_streaks_days_toward_shield_ck CHECK (days_toward_next_shield >= 0)
);
