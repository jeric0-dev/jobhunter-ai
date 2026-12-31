ALTER TABLE jobs ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMPTZ;
ALTER TABLE jobs ADD COLUMN IF NOT EXISTS archived_at TIMESTAMPTZ;
CREATE INDEX IF NOT EXISTS idx_jobs_active ON jobs(discovered_at DESC) WHERE deleted_at IS NULL;

ALTER TABLE applications ADD COLUMN IF NOT EXISTS resume_version_id UUID;
ALTER TABLE applications ADD COLUMN IF NOT EXISTS submission_url TEXT;

CREATE TABLE resume_versions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(200) NOT NULL,
  file_name VARCHAR(300),
  content_text TEXT NOT NULL DEFAULT '',
  is_master BOOLEAN NOT NULL DEFAULT false,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX IF NOT EXISTS uq_resume_master ON resume_versions(is_master) WHERE is_master=true;
ALTER TABLE applications ADD CONSTRAINT fk_app_resume_version FOREIGN KEY (resume_version_id) REFERENCES resume_versions(id) ON DELETE SET NULL;

CREATE TABLE application_questions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  application_id UUID NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
  question_text TEXT NOT NULL,
  question_type VARCHAR(40) NOT NULL DEFAULT 'TEXT',
  required BOOLEAN NOT NULL DEFAULT true,
  suggested_answer TEXT,
  answer_text TEXT,
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  CHECK (status IN ('PENDING','ANSWERED','REVIEWED'))
);
CREATE INDEX idx_application_questions_status ON application_questions(status, created_at DESC);

CREATE TABLE application_events (
  id BIGSERIAL PRIMARY KEY,
  application_id UUID NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
  event_type VARCHAR(60) NOT NULL,
  details TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
