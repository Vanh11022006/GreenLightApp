CREATE SEQUENCE account_referral_code_seq;

ALTER TABLE account
    ADD COLUMN referral_code text NOT NULL DEFAULT ('GL' || nextval('account_referral_code_seq')),
    ADD COLUMN referred_by varchar(10) REFERENCES account(phone),
    ADD COLUMN created_at timestamptz,
    ADD CONSTRAINT account_referral_code_key UNIQUE (referral_code),
    ADD CONSTRAINT account_no_self_referral CHECK (referred_by <> phone);

ALTER TABLE account ALTER COLUMN created_at SET DEFAULT clock_timestamp();
ALTER TABLE otp_challenge ADD COLUMN referred_by varchar(10) REFERENCES account(phone);

CREATE INDEX account_referred_by_idx ON account(referred_by, created_at DESC, phone)
    WHERE referred_by IS NOT NULL;
