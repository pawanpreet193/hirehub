CREATE OR REPLACE FUNCTION set_duplicate_application()
RETURNS TRIGGER AS $$
DECLARE
    existing_application_id UUID;
BEGIN
    SELECT a.id
      INTO existing_application_id
      FROM applications a
      JOIN job_postings jp_existing ON jp_existing.id = a.job_posting_id
      JOIN job_postings jp_new ON jp_new.id = NEW.job_posting_id
      JOIN users existing_candidate ON existing_candidate.id = a.candidate_id
      JOIN users new_candidate ON new_candidate.id = NEW.candidate_id
     WHERE jp_existing.company_id = jp_new.company_id
       AND lower(existing_candidate.email) = lower(new_candidate.email)
       AND a.id <> NEW.id
       AND a.created_at >= now() - interval '30 days'
     ORDER BY a.created_at DESC
     LIMIT 1;

    IF existing_application_id IS NOT NULL THEN
        NEW.duplicate_of = existing_application_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_set_duplicate_application
BEFORE INSERT ON applications
FOR EACH ROW
EXECUTE FUNCTION set_duplicate_application();
