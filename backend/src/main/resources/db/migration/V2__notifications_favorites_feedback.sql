CREATE TABLE registration_notification (
    id uuid PRIMARY KEY,
    registration_id text NOT NULL REFERENCES registration(id),
    status text NOT NULL CHECK (status IN ('APPROVED', 'REJECTED', 'COMPLETED')),
    rejection_reason text,
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    read_at timestamptz,
    UNIQUE (registration_id, status),
    CHECK ((status = 'REJECTED') = (rejection_reason IS NOT NULL))
);

CREATE TABLE favorite_project (
    owner varchar(10) NOT NULL REFERENCES account(phone),
    project_id text NOT NULL REFERENCES project(id),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (owner, project_id)
);
CREATE INDEX favorite_project_owner_date_idx ON favorite_project(owner, created_at DESC, project_id);

CREATE TABLE registration_feedback (
    id uuid PRIMARY KEY,
    registration_id text NOT NULL REFERENCES registration(id),
    content text NOT NULL CHECK (char_length(btrim(content)) BETWEEN 1 AND 2000),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    reply text CHECK (char_length(btrim(reply)) BETWEEN 1 AND 2000),
    replied_by varchar(10) REFERENCES account(phone),
    replied_at timestamptz,
    CHECK ((reply IS NULL AND replied_by IS NULL AND replied_at IS NULL)
        OR (reply IS NOT NULL AND replied_by IS NOT NULL AND replied_at IS NOT NULL))
);
CREATE INDEX registration_feedback_order_idx ON registration_feedback(registration_id, created_at DESC, id);
