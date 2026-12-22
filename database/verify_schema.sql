-- Run with psql -v ON_ERROR_STOP=1 -f after applying dev_seed.sql.
-- All verification changes are rolled back.
BEGIN;

CREATE FUNCTION pg_temp.expect_constraint(command TEXT, expected_state TEXT, expected_name TEXT)
RETURNS VOID LANGUAGE plpgsql AS $$
DECLARE
    actual_state TEXT;
    actual_name TEXT;
BEGIN
    BEGIN
        EXECUTE command;
    EXCEPTION WHEN integrity_constraint_violation THEN
        GET STACKED DIAGNOSTICS actual_state = RETURNED_SQLSTATE, actual_name = CONSTRAINT_NAME;
        IF actual_state IS DISTINCT FROM expected_state OR actual_name IS DISTINCT FROM expected_name THEN
            RAISE EXCEPTION 'Expected % (%), got % (%)', expected_name, expected_state, actual_name, actual_state;
        END IF;
        RETURN;
    END;
    RAISE EXCEPTION 'Expected % to reject the statement', expected_name;
END;
$$;

DO $$
BEGIN
    IF (SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE') <> 8
        OR (SELECT count(*) FROM users) <> 2
        OR (SELECT count(*) FROM lessons) <> 1
        OR (SELECT array_agg(position ORDER BY position) FROM listening_segments) IS DISTINCT FROM ARRAY[0, 1, 2]
    THEN
        RAISE EXCEPTION 'Expected eight tables and the development fixture on a clean database';
    END IF;
END;
$$;

SELECT pg_temp.expect_constraint($sql$
    INSERT INTO users (id, full_name, email, password_hash)
    VALUES (gen_random_uuid(), 'Duplicate', 'AUTHOR@example.test', 'FIXTURE_LOGIN_DISABLED')
$sql$, '23505', 'users_email_ci_uq');

SELECT pg_temp.expect_constraint($sql$
    UPDATE listening_segments SET position = 1 WHERE position = 0
$sql$, '23505', 'segments_lesson_position_uq');

SELECT pg_temp.expect_constraint($sql$
    UPDATE listening_segments SET end_ms = start_ms WHERE position = 0
$sql$, '23514', 'segments_time_range_ck');

INSERT INTO lessons (id, created_by, title, youtube_url, duration_seconds, topic, level, subtitle_file_name)
SELECT '20000000-0000-0000-0000-000000000002', created_by, 'Same video, different lesson', youtube_url,
       duration_seconds, topic, level, 'db01-other.srt'
FROM lessons WHERE id = '20000000-0000-0000-0000-000000000001';

INSERT INTO listening_segments (id, lesson_id, position, start_ms, end_ms, transcript)
VALUES ('30000000-0000-0000-0000-000000000004', '20000000-0000-0000-0000-000000000002',
        0, 0, 1000, 'Hello.');

INSERT INTO listening_attempts (id, user_id, lesson_id) VALUES
    ('40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000001'),
    ('40000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000001');

INSERT INTO attempt_answers (attempt_id, segment_id, lesson_id, answer_text, correct_word_count, total_word_count, is_correct) VALUES
    ('40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', '', 0, 6, FALSE),
    ('40000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', 'Good morning.', 2, 6, FALSE);

SELECT pg_temp.expect_constraint($sql$
    INSERT INTO attempt_answers SELECT * FROM attempt_answers
$sql$, '23505', 'attempt_answers_pk');

SELECT pg_temp.expect_constraint($sql$
    UPDATE attempt_answers SET segment_id = '30000000-0000-0000-0000-000000000004'
    WHERE attempt_id = '40000000-0000-0000-0000-000000000001'
$sql$, '23503', 'answers_segment_lesson_fk');

SELECT pg_temp.expect_constraint($sql$
    INSERT INTO attempt_answers (attempt_id, segment_id, lesson_id, answer_text, correct_word_count, total_word_count, is_correct)
    VALUES ('40000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000004',
        '20000000-0000-0000-0000-000000000002', 'Hello.', 1, 1, TRUE)
$sql$, '23503', 'answers_attempt_lesson_fk');

SELECT pg_temp.expect_constraint($sql$
    UPDATE attempt_answers SET correct_word_count = total_word_count + 1
$sql$, '23514', 'answers_word_counts_ck');

SELECT pg_temp.expect_constraint($sql$
    DELETE FROM lessons WHERE id = '20000000-0000-0000-0000-000000000001'
$sql$, '23503', 'attempts_lesson_fk');

DELETE FROM lessons WHERE id = '20000000-0000-0000-0000-000000000002';

INSERT INTO pets (id, user_id, name) VALUES
    (gen_random_uuid(), '10000000-0000-0000-0000-000000000002', 'Bee');

INSERT INTO study_streaks (user_id) VALUES ('10000000-0000-0000-0000-000000000002');
UPDATE study_streaks SET shield_count = 2;

SELECT pg_temp.expect_constraint($sql$
    INSERT INTO pets (id, user_id, name) SELECT gen_random_uuid(), user_id, 'Ant' FROM pets
$sql$, '23505', 'pets_user_id_key');

SELECT pg_temp.expect_constraint($sql$
    INSERT INTO study_streaks SELECT * FROM study_streaks
$sql$, '23505', 'study_streaks_pkey');

SELECT pg_temp.expect_constraint('UPDATE study_streaks SET shield_count = -1', '23514', 'study_streaks_shield_count_ck');
SELECT pg_temp.expect_constraint('UPDATE study_streaks SET shield_count = 3', '23514', 'study_streaks_shield_count_ck');

ROLLBACK;
SELECT 'DB-01 schema checks passed' AS result;
