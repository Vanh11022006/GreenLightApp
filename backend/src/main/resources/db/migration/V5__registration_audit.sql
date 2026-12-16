CREATE TABLE registration_audit (
    sequence_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    registration_id text NOT NULL REFERENCES registration(id),
    event text NOT NULL CHECK (event IN ('CREATED','PAID','APPROVED','REJECTED','REFUNDED','COMPLETED')),
    actor_name text NOT NULL,
    status text CHECK (status IN ('UNPAID','PENDING','APPROVED','REJECTED','COMPLETED')),
    reason text,
    wallet_entry_id text UNIQUE REFERENCES wallet_entry(id),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    UNIQUE (registration_id, event),
    CHECK ((event IN ('PAID','REFUNDED')) = (wallet_entry_id IS NOT NULL)),
    CHECK ((event = 'REJECTED') = (reason IS NOT NULL))
);

CREATE INDEX registration_audit_timeline_idx ON registration_audit(registration_id, sequence_id DESC);
