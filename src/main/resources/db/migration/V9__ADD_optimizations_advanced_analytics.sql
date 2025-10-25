-- PracticeLog sorguları için
CREATE INDEX IF NOT EXISTS ix_practice_user_created ON practice_logs (user_id, created_at);

-- UserWordStat filtreleri için
CREATE INDEX IF NOT EXISTS ix_stat_user_repef ON user_word_stats (user_id, repetitions, easiness);
CREATE INDEX IF NOT EXISTS ix_stat_user_next ON user_word_stats (user_id, next_review_at);
