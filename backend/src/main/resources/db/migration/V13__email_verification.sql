ALTER TABLE account ADD COLUMN verified_email text UNIQUE;

CREATE TABLE email_otp (
    phone varchar(10) NOT NULL,
    purpose text NOT NULL CHECK (purpose IN ('register', 'reset', 'verify_email')),
    email text NOT NULL,
    otp_hash text,
    reset_hash text,
    sent_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    expires_at timestamptz NOT NULL,
    attempts integer NOT NULL DEFAULT 0 CHECK (attempts BETWEEN 0 AND 5),
    PRIMARY KEY (phone, purpose),
    CHECK ((otp_hash IS NULL) <> (reset_hash IS NULL))
);

CREATE TABLE email_otp_delivery (
    email text NOT NULL,
    sent_at timestamptz NOT NULL DEFAULT clock_timestamp()
);
CREATE INDEX email_otp_delivery_recipient_idx ON email_otp_delivery(email, sent_at);
CREATE INDEX email_otp_delivery_time_idx ON email_otp_delivery(sent_at);
