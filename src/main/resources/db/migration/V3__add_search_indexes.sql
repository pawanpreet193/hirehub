CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX IF NOT EXISTS idx_users_name_trgm ON users USING GIN (full_name gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_users_email_trgm ON users USING GIN (email gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_job_postings_title_trgm ON job_postings USING GIN (title gin_trgm_ops);
CREATE INDEX IF NOT EXISTS idx_applications_stage_created ON applications(current_stage, created_at DESC);
