ALTER TABLE registration_audit
    ADD COLUMN completed_on date,
    ADD COLUMN completion_source text,
    DROP CONSTRAINT registration_audit_event_check,
    ADD CONSTRAINT registration_audit_event_check
        CHECK (event IN ('CREATED','PAID','APPROVED','REJECTED','REFUNDED','COMPLETED','COMPLETION_DATE_ADDED')),
    ADD CONSTRAINT registration_audit_completion_data_check CHECK (
        (event = 'COMPLETION_DATE_ADDED' AND completed_on IS NOT NULL AND completion_source IS NOT NULL
            AND length(btrim(completion_source)) BETWEEN 1 AND 1000)
        OR (event <> 'COMPLETION_DATE_ADDED' AND completed_on IS NULL AND completion_source IS NULL)
    );
