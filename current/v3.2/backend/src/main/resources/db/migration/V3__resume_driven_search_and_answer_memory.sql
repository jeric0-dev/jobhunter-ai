CREATE TABLE candidate_master_data (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  data_key VARCHAR(100) NOT NULL UNIQUE,
  display_label VARCHAR(160) NOT NULL,
  data_value TEXT NOT NULL,
  source VARCHAR(40) NOT NULL DEFAULT 'USER_VERIFIED',
  verified BOOLEAN NOT NULL DEFAULT true,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE application_answer_memory (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  question_text TEXT NOT NULL,
  normalized_question TEXT NOT NULL,
  answer_text TEXT NOT NULL,
  source_application_id UUID REFERENCES applications(id) ON DELETE SET NULL,
  verified BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_answer_memory_normalized
  ON application_answer_memory(normalized_question, created_at DESC);
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS search_query TEXT;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS source_posted_text VARCHAR(120);
INSERT INTO candidate_master_data(data_key, display_label, data_value, source, verified)
SELECT 'notice_period', 'Notice period', notice_period_days::text || ' days', 'PROFILE', true
FROM candidate_profile ORDER BY id LIMIT 1
ON CONFLICT(data_key) DO NOTHING;
INSERT INTO candidate_master_data(data_key, display_label, data_value, source, verified)
SELECT 'current_title', 'Current / primary job title', current_title, 'PROFILE', true
FROM candidate_profile ORDER BY id LIMIT 1
ON CONFLICT(data_key) DO NOTHING;
