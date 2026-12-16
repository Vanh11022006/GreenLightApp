ALTER TABLE account ADD COLUMN seed_balance bigint NOT NULL DEFAULT 0 CHECK (seed_balance >= 0);
ALTER TABLE registration ADD COLUMN seed_cost integer CHECK (seed_cost > 0);

CREATE TABLE seed_entry (
    id text PRIMARY KEY,
    owner varchar(10) NOT NULL REFERENCES account(phone),
    kind text NOT NULL CHECK (kind IN ('CHECK_IN', 'REDEMPTION', 'REFUND')),
    amount integer NOT NULL,
    balance bigint NOT NULL CHECK (balance >= 0),
    checkin_on date,
    cycle_day integer CHECK (cycle_day BETWEEN 1 AND 7),
    registration_id text REFERENCES registration(id),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    UNIQUE (owner, checkin_on),
    UNIQUE (registration_id, kind),
    CHECK (
        (kind = 'CHECK_IN' AND registration_id IS NULL AND checkin_on IS NOT NULL AND cycle_day IS NOT NULL
            AND ((cycle_day <> 7 AND amount = 100) OR (cycle_day = 7 AND amount BETWEEN 100 AND 1000)))
        OR (kind = 'REDEMPTION' AND amount < 0 AND registration_id IS NOT NULL AND checkin_on IS NULL AND cycle_day IS NULL)
        OR (kind = 'REFUND' AND amount > 0 AND registration_id IS NOT NULL AND checkin_on IS NULL AND cycle_day IS NULL)
    )
);
CREATE INDEX seed_entry_history_idx ON seed_entry(owner, created_at DESC, id);

ALTER TABLE registration_audit
    DROP CONSTRAINT registration_audit_event_check,
    ADD CONSTRAINT registration_audit_event_check CHECK (event IN (
        'CREATED','PAID','APPROVED','REJECTED','REFUNDED','COMPLETED','COMPLETION_DATE_ADDED','SEED_REDEEMED','SEED_REFUNDED'
    ));
