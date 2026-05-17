CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TYPE user_role AS ENUM ('HR_MANAGER','RECRUITER','HIRING_MANAGER','INTERVIEWER','CANDIDATE');
CREATE TYPE application_stage AS ENUM ('APPLIED','SCREENING','TECHNICAL_ROUND_1','TECHNICAL_ROUND_2','HR_INTERVIEW','OFFER_GENERATED','OFFER_ACCEPTED','OFFER_REJECTED','REJECTED','WITHDRAWN','HIRED');
CREATE TYPE interview_type AS ENUM ('PHONE','VIDEO','IN_PERSON','TECHNICAL','CASE_STUDY');
CREATE TYPE offer_status AS ENUM ('DRAFT','SENT','ACCEPTED','DECLINED','EXPIRED','WITHDRAWN');
CREATE TYPE job_type AS ENUM ('FULL_TIME','PART_TIME','CONTRACT','INTERNSHIP');
CREATE TYPE experience_level AS ENUM ('ENTRY','JUNIOR','MID','SENIOR','LEAD','EXECUTIVE');
CREATE TYPE job_status AS ENUM ('DRAFT','ACTIVE','PAUSED','CLOSED');
CREATE TYPE application_source AS ENUM ('DIRECT','REFERRAL','LINKEDIN','NAUKRI','INTERNSHALA','OTHER');
CREATE TYPE document_type AS ENUM ('RESUME','COVER_LETTER','OFFER_LETTER','ID_PROOF','OTHER');
CREATE TYPE interview_status AS ENUM ('SCHEDULED','COMPLETED','CANCELLED','NO_SHOW','RESCHEDULED');
CREATE TYPE interview_recommendation AS ENUM ('STRONG_YES','YES','NO','STRONG_NO');
CREATE TYPE notification_type AS ENUM ('STAGE_CHANGE','INTERVIEW_SCHEDULED','OFFER_SENT','APPLICATION_RECEIVED','SCORECARD_SUBMITTED','REMINDER');

CREATE TABLE companies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    industry VARCHAR(255),
    logo_url VARCHAR(1024),
    website VARCHAR(1024),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(50),
    role user_role NOT NULL,
    company_id UUID REFERENCES companies(id) ON DELETE RESTRICT,
    avatar_url VARCHAR(1024),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID
);

CREATE TABLE job_postings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    requirements TEXT,
    location VARCHAR(255),
    job_type job_type,
    experience_level experience_level,
    salary_min NUMERIC(14,2),
    salary_max NUMERIC(14,2),
    currency VARCHAR(3) DEFAULT 'USD',
    status job_status DEFAULT 'DRAFT',
    department VARCHAR(255),
    skills_required TEXT[] NOT NULL DEFAULT '{}',
    created_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    hiring_manager_id UUID REFERENCES users(id) ON DELETE SET NULL,
    posted_at TIMESTAMPTZ,
    closes_at TIMESTAMPTZ,
    max_applicants INT,
    remote BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    CONSTRAINT chk_job_salary_range CHECK (salary_min IS NULL OR salary_max IS NULL OR salary_min <= salary_max)
);

CREATE TABLE job_posting_skills (
    job_posting_id UUID NOT NULL REFERENCES job_postings(id) ON DELETE CASCADE,
    skill VARCHAR(120) NOT NULL
);

CREATE TABLE applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_posting_id UUID NOT NULL REFERENCES job_postings(id) ON DELETE CASCADE,
    candidate_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    current_stage application_stage NOT NULL DEFAULT 'APPLIED',
    cover_letter TEXT,
    years_experience INT,
    current_salary NUMERIC(14,2),
    expected_salary NUMERIC(14,2),
    notice_period_days INT,
    source application_source,
    referral_by UUID REFERENCES users(id) ON DELETE SET NULL,
    recruiter_id UUID REFERENCES users(id) ON DELETE SET NULL,
    duplicate_of UUID REFERENCES applications(id) ON DELETE SET NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    CONSTRAINT uq_application_job_candidate UNIQUE (job_posting_id, candidate_id)
);

CREATE TABLE application_stage_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    from_stage application_stage,
    to_stage application_stage NOT NULL,
    changed_by UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID REFERENCES applications(id) ON DELETE CASCADE,
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    document_type document_type,
    file_name VARCHAR(255),
    s3_key VARCHAR(1024),
    s3_url VARCHAR(2048),
    file_size_bytes BIGINT,
    mime_type VARCHAR(255),
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_document_owner CHECK (application_id IS NOT NULL OR user_id IS NOT NULL)
);

CREATE TABLE interviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL REFERENCES applications(id) ON DELETE CASCADE,
    scheduled_by UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    interview_type interview_type NOT NULL,
    scheduled_at TIMESTAMPTZ NOT NULL,
    duration_minutes INT NOT NULL CHECK (duration_minutes > 0),
    location_or_link TEXT,
    status interview_status NOT NULL DEFAULT 'SCHEDULED',
    notes TEXT,
    meeting_link VARCHAR(1024),
    calendar_event_id VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID
);

CREATE TABLE interview_interviewers (
    interview_id UUID NOT NULL REFERENCES interviews(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    lead BOOLEAN NOT NULL DEFAULT false,
    PRIMARY KEY (interview_id, user_id)
);

CREATE TABLE interview_scorecards (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    interview_id UUID NOT NULL REFERENCES interviews(id) ON DELETE CASCADE,
    interviewer_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    overall_rating INT CHECK (overall_rating BETWEEN 1 AND 5),
    technical_skills INT CHECK (technical_skills BETWEEN 1 AND 5),
    communication INT CHECK (communication BETWEEN 1 AND 5),
    problem_solving INT CHECK (problem_solving BETWEEN 1 AND 5),
    culture_fit INT CHECK (culture_fit BETWEEN 1 AND 5),
    strengths TEXT,
    weaknesses TEXT,
    recommendation interview_recommendation,
    notes TEXT,
    submitted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID,
    CONSTRAINT uq_scorecard_interview_interviewer UNIQUE (interview_id, interviewer_id)
);

CREATE TABLE offers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL UNIQUE REFERENCES applications(id) ON DELETE CASCADE,
    created_by_user_id UUID NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
    designation VARCHAR(255),
    department VARCHAR(255),
    joining_date DATE,
    base_salary NUMERIC(14,2),
    bonus NUMERIC(14,2),
    equity VARCHAR(255),
    offer_letter_s3_key VARCHAR(1024),
    status offer_status DEFAULT 'DRAFT',
    valid_until DATE,
    sent_at TIMESTAMPTZ,
    responded_at TIMESTAMPTZ,
    candidate_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID
);

CREATE TABLE workflow_configurations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    stages TEXT[] NOT NULL DEFAULT '{}',
    default_configuration BOOLEAN NOT NULL DEFAULT false,
    created_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ,
    created_by UUID,
    updated_by UUID
);

CREATE TABLE workflow_configuration_stages (
    workflow_configuration_id UUID NOT NULL REFERENCES workflow_configurations(id) ON DELETE CASCADE,
    stage_order INT NOT NULL,
    stage application_stage NOT NULL,
    PRIMARY KEY (workflow_configuration_id, stage_order)
);

CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    notification_type notification_type,
    reference_id UUID,
    reference_type VARCHAR(100),
    read BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_users_company_role ON users(company_id, role);
CREATE INDEX idx_job_postings_company_status ON job_postings(company_id, status);
CREATE INDEX idx_job_skills_gin ON job_postings USING GIN (skills_required);
CREATE INDEX idx_job_posting_skills_skill ON job_posting_skills(skill);
CREATE INDEX idx_applications_job_stage ON applications(job_posting_id, current_stage);
CREATE INDEX idx_applications_candidate ON applications(candidate_id);
CREATE INDEX idx_applications_recruiter_stage ON applications(recruiter_id, current_stage);
CREATE INDEX idx_stage_history_application_created ON application_stage_history(application_id, created_at);
CREATE INDEX idx_interviews_scheduled ON interviews(scheduled_at, status);
CREATE INDEX idx_notifications_user_read_created ON notifications(user_id, read, created_at DESC);

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_users_updated_at BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_job_postings_updated_at BEFORE UPDATE ON job_postings FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_applications_updated_at BEFORE UPDATE ON applications FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_interviews_updated_at BEFORE UPDATE ON interviews FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_interview_scorecards_updated_at BEFORE UPDATE ON interview_scorecards FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_offers_updated_at BEFORE UPDATE ON offers FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trg_workflow_configurations_updated_at BEFORE UPDATE ON workflow_configurations FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

INSERT INTO companies (id, name, industry, logo_url, website) VALUES
('00000000-0000-0000-0000-000000000001', 'Acme Talent Labs', 'SaaS', null, 'https://acme.example'),
('00000000-0000-0000-0000-000000000002', 'Northstar Health', 'Healthcare', null, 'https://northstar.example');

INSERT INTO users (id, email, password_hash, full_name, phone, role, company_id, active) VALUES
('10000000-0000-0000-0000-000000000001', 'hr@acme.example', '$2a$10$Z6VAVD3rT/09ATYqyI.lVO7rn2B4tGVtCC4vHSR.MOYu6ixxN8zFu', 'Maya HR Manager', '+1-555-0101', 'HR_MANAGER', '00000000-0000-0000-0000-000000000001', true),
('10000000-0000-0000-0000-000000000002', 'recruiter@acme.example', '$2a$10$Z6VAVD3rT/09ATYqyI.lVO7rn2B4tGVtCC4vHSR.MOYu6ixxN8zFu', 'Ravi Recruiter', '+1-555-0102', 'RECRUITER', '00000000-0000-0000-0000-000000000001', true),
('10000000-0000-0000-0000-000000000003', 'hm@acme.example', '$2a$10$Z6VAVD3rT/09ATYqyI.lVO7rn2B4tGVtCC4vHSR.MOYu6ixxN8zFu', 'Hannah Hiring Manager', '+1-555-0103', 'HIRING_MANAGER', '00000000-0000-0000-0000-000000000001', true),
('10000000-0000-0000-0000-000000000004', 'interviewer@acme.example', '$2a$10$Z6VAVD3rT/09ATYqyI.lVO7rn2B4tGVtCC4vHSR.MOYu6ixxN8zFu', 'Iris Interviewer', '+1-555-0104', 'INTERVIEWER', '00000000-0000-0000-0000-000000000001', true),
('10000000-0000-0000-0000-000000000005', 'candidate@example.com', '$2a$10$Z6VAVD3rT/09ATYqyI.lVO7rn2B4tGVtCC4vHSR.MOYu6ixxN8zFu', 'Carlos Candidate', '+1-555-0105', 'CANDIDATE', null, true),
('10000000-0000-0000-0000-000000000006', 'candidate2@example.com', '$2a$10$Z6VAVD3rT/09ATYqyI.lVO7rn2B4tGVtCC4vHSR.MOYu6ixxN8zFu', 'Nia Candidate', '+1-555-0106', 'CANDIDATE', null, true);

INSERT INTO job_postings (id, company_id, title, description, requirements, location, job_type, experience_level, salary_min, salary_max, currency, status, department, skills_required, created_by_user_id, hiring_manager_id, posted_at, closes_at, max_applicants, remote) VALUES
('20000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000001', 'Senior Backend Engineer', 'Build resilient hiring workflow services.', 'Java, Spring Boot, PostgreSQL, Redis', 'New York, NY', 'FULL_TIME', 'SENIOR', 135000, 165000, 'USD', 'ACTIVE', 'Engineering', ARRAY['Java','Spring Boot','PostgreSQL'], '10000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000003', now() - interval '7 days', now() + interval '45 days', 100, true),
('20000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000001', 'Product Designer', 'Design calm, enterprise-grade recruiting workflows.', 'Figma, UX Research, Design Systems', 'Austin, TX', 'FULL_TIME', 'MID', 105000, 135000, 'USD', 'ACTIVE', 'Design', ARRAY['Figma','Design Systems'], '10000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000003', now() - interval '4 days', now() + interval '35 days', 60, true),
('20000000-0000-0000-0000-000000000003', '00000000-0000-0000-0000-000000000001', 'Recruiting Operations Analyst', 'Improve recruiting metrics and funnel operations.', 'SQL, Excel, Analytics, ATS', 'Chicago, IL', 'CONTRACT', 'JUNIOR', 65000, 85000, 'USD', 'PAUSED', 'People Ops', ARRAY['SQL','Analytics'], '10000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000003', now() - interval '15 days', now() + interval '20 days', 40, false);

INSERT INTO job_posting_skills (job_posting_id, skill) VALUES
('20000000-0000-0000-0000-000000000001', 'Java'),
('20000000-0000-0000-0000-000000000001', 'Spring Boot'),
('20000000-0000-0000-0000-000000000001', 'PostgreSQL'),
('20000000-0000-0000-0000-000000000002', 'Figma'),
('20000000-0000-0000-0000-000000000002', 'Design Systems'),
('20000000-0000-0000-0000-000000000003', 'SQL'),
('20000000-0000-0000-0000-000000000003', 'Analytics');

INSERT INTO applications (id, job_posting_id, candidate_id, current_stage, cover_letter, years_experience, expected_salary, notice_period_days, source, recruiter_id) VALUES
('30000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000005', 'APPLIED', 'Excited to build hiring systems at scale.', 7, 155000, 30, 'DIRECT', '10000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000006', 'SCREENING', 'I enjoy turning complex workflows into humane tools.', 5, 125000, 45, 'LINKEDIN', '10000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000003', '20000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000005', 'TECHNICAL_ROUND_1', 'Analytics-heavy recruiting ops is my sweet spot.', 3, 80000, 15, 'REFERRAL', '10000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000004', '20000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000006', 'HR_INTERVIEW', 'Backend platforms and people systems are a great pairing.', 8, 160000, 30, 'NAUKRI', '10000000-0000-0000-0000-000000000002'),
('30000000-0000-0000-0000-000000000005', '20000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000005', 'OFFER_GENERATED', 'Design systems are strongest when they serve operators.', 6, 132000, 20, 'OTHER', '10000000-0000-0000-0000-000000000002');

INSERT INTO application_stage_history (application_id, from_stage, to_stage, changed_by, notes) VALUES
('30000000-0000-0000-0000-000000000001', null, 'APPLIED', '10000000-0000-0000-0000-000000000005', 'Application submitted'),
('30000000-0000-0000-0000-000000000002', 'APPLIED', 'SCREENING', '10000000-0000-0000-0000-000000000002', 'Moved to recruiter screen'),
('30000000-0000-0000-0000-000000000003', 'SCREENING', 'TECHNICAL_ROUND_1', '10000000-0000-0000-0000-000000000002', 'Ready for technical interview'),
('30000000-0000-0000-0000-000000000004', 'TECHNICAL_ROUND_1', 'HR_INTERVIEW', '10000000-0000-0000-0000-000000000003', 'Strong technical result'),
('30000000-0000-0000-0000-000000000005', 'HR_INTERVIEW', 'OFFER_GENERATED', '10000000-0000-0000-0000-000000000001', 'Offer approved');

INSERT INTO workflow_configurations (id, company_id, name, stages, default_configuration, created_by_user_id) VALUES
('40000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000001', 'Default Hiring Pipeline', ARRAY['APPLIED','SCREENING','TECHNICAL_ROUND_1','TECHNICAL_ROUND_2','HR_INTERVIEW','OFFER_GENERATED','HIRED'], true, '10000000-0000-0000-0000-000000000001');

INSERT INTO workflow_configuration_stages (workflow_configuration_id, stage_order, stage) VALUES
('40000000-0000-0000-0000-000000000001', 0, 'APPLIED'),
('40000000-0000-0000-0000-000000000001', 1, 'SCREENING'),
('40000000-0000-0000-0000-000000000001', 2, 'TECHNICAL_ROUND_1'),
('40000000-0000-0000-0000-000000000001', 3, 'TECHNICAL_ROUND_2'),
('40000000-0000-0000-0000-000000000001', 4, 'HR_INTERVIEW'),
('40000000-0000-0000-0000-000000000001', 5, 'OFFER_GENERATED'),
('40000000-0000-0000-0000-000000000001', 6, 'HIRED');
