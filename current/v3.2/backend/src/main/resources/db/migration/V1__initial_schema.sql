CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE candidate_profile (
  id BIGSERIAL PRIMARY KEY,
  full_name VARCHAR(200), email VARCHAR(320), phone VARCHAR(50), current_title VARCHAR(200) NOT NULL DEFAULT 'Java Backend Developer',
  experience_years NUMERIC(3,1) NOT NULL DEFAULT 3.0, current_ctc_text VARCHAR(100), expected_ctc_min_lpa NUMERIC(5,2) NOT NULL DEFAULT 12,
  expected_ctc_max_lpa NUMERIC(5,2) NOT NULL DEFAULT 18, notice_period_days INTEGER NOT NULL DEFAULT 60,
  preferred_locations TEXT NOT NULL DEFAULT 'India', preferred_work_modes TEXT NOT NULL DEFAULT 'REMOTE,HYBRID,ONSITE',
  preferred_company_types TEXT NOT NULL DEFAULT 'PRODUCT', created_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE candidate_skills (
  id BIGSERIAL PRIMARY KEY, profile_id BIGINT NOT NULL REFERENCES candidate_profile(id) ON DELETE CASCADE,
  skill VARCHAR(100) NOT NULL, proficiency VARCHAR(30) NOT NULL DEFAULT 'WORKING', years_experience NUMERIC(3,1), UNIQUE(profile_id, skill)
);
CREATE TABLE jobs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), source VARCHAR(30) NOT NULL, external_id VARCHAR(250) NOT NULL,
  title VARCHAR(300) NOT NULL, company VARCHAR(250) NOT NULL, location VARCHAR(300), work_mode VARCHAR(40),
  url TEXT NOT NULL, description TEXT, salary_text VARCHAR(200), experience_text VARCHAR(200),
  match_score INTEGER, match_breakdown JSONB, recommendation VARCHAR(40) NOT NULL DEFAULT 'DISCOVERED',
  posted_at TIMESTAMPTZ, discovered_at TIMESTAMPTZ NOT NULL DEFAULT now(), updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(source, external_id)
);
CREATE INDEX idx_jobs_score ON jobs(match_score DESC NULLS LAST);
CREATE INDEX idx_jobs_discovered ON jobs(discovered_at DESC);
CREATE TABLE applications (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(), job_id UUID NOT NULL UNIQUE REFERENCES jobs(id) ON DELETE CASCADE,
  status VARCHAR(40) NOT NULL DEFAULT 'READY_TO_APPLY', notes TEXT, prepared_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  applied_at TIMESTAMPTZ, updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE job_alert_imports (
  id BIGSERIAL PRIMARY KEY, source VARCHAR(30) NOT NULL, raw_subject TEXT, raw_content TEXT,
  imported_at TIMESTAMPTZ NOT NULL DEFAULT now(), processed BOOLEAN NOT NULL DEFAULT false
);
INSERT INTO candidate_profile (current_title, experience_years, expected_ctc_min_lpa, expected_ctc_max_lpa, notice_period_days, preferred_locations, preferred_work_modes, preferred_company_types)
VALUES ('Java Backend Developer', 3.0, 12, 18, 60, 'India;Bengaluru;Chandigarh;Himachal Pradesh', 'REMOTE,HYBRID,ONSITE', 'PRODUCT');
INSERT INTO candidate_skills(profile_id, skill) VALUES
(1,'Java'),(1,'Spring Boot'),(1,'Microservices'),(1,'REST APIs'),(1,'Apache Kafka'),(1,'PostgreSQL'),(1,'MySQL'),(1,'Maven'),(1,'Docker'),(1,'Kubernetes'),(1,'AWS'),(1,'Git');
