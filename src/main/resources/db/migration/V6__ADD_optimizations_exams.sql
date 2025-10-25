CREATE INDEX IF NOT EXISTS ix_exams_examname ON exam_appearances (lower(exam_name));
CREATE INDEX IF NOT EXISTS ix_words_pos ON words (lower(part_of_speech));