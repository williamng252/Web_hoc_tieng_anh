CREATE UNIQUE INDEX users_email_ci_uq ON users (lower(email));
ALTER TABLE attempt_answers ADD CONSTRAINT answers_attempt_lesson_fk FOREIGN KEY (attempt_id, lesson_id) REFERENCES listening_attempts (id, lesson_id);
ALTER TABLE attempt_answers ADD CONSTRAINT answers_segment_lesson_fk FOREIGN KEY (segment_id, lesson_id) REFERENCES listening_segments (id, lesson_id);
ALTER TABLE attempt_answer_words ADD CONSTRAINT answer_words_position_ck CHECK (word_index >= 0);
