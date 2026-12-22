-- Development data only. The two password_hash values are non-login markers.
INSERT INTO users (id, full_name, email, password_hash) VALUES
    ('10000000-0000-0000-0000-000000000001', 'Demo Author', 'author@example.test', 'FIXTURE_LOGIN_DISABLED'),
    ('10000000-0000-0000-0000-000000000002', 'Demo Learner', 'learner@example.test', 'FIXTURE_LOGIN_DISABLED');

INSERT INTO lessons (
    id, created_by, title, youtube_url, duration_seconds, topic, level, subtitle_file_name
) VALUES (
    '20000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001',
    'A morning at the café', 'https://www.youtube.com/watch?v=DemoVideo01', 10,
    'Everyday English', 'A1', 'db01-sample.srt'
);

INSERT INTO listening_segments (id, lesson_id, position, start_ms, end_ms, transcript) VALUES
    ('30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001',
        0, 500, 3000, 'Good morning. What would you like?'),
    ('30000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000001',
        1, 3200, 6200, 'I would like a cup of tea, please.'),
    ('30000000-0000-0000-0000-000000000003', '20000000-0000-0000-0000-000000000001',
        2, 6500, 9500, 'Of course. Please take a seat.');
