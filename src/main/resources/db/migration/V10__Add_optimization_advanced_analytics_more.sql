
CREATE INDEX IF NOT EXISTS ix_practice_user_word    ON practice_logs (user_id, word_id);
CREATE INDEX IF NOT EXISTS ix_words_pos_lower       ON words (LOWER(part_of_speech));