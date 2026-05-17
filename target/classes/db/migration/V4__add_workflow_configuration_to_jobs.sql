ALTER TABLE job_postings
ADD COLUMN IF NOT EXISTS workflow_configuration_id UUID REFERENCES workflow_configurations(id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_job_postings_workflow_configuration ON job_postings(workflow_configuration_id);
