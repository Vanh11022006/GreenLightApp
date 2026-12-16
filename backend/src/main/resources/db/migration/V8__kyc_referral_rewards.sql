ALTER TABLE account
    ADD COLUMN kyc_status integer NOT NULL DEFAULT -1 CHECK (kyc_status IN (-1, 0, 1));

ALTER TABLE wallet_entry
    ALTER COLUMN registration_id DROP NOT NULL,
    ADD COLUMN referred_phone varchar(10) REFERENCES account(phone),
    DROP CONSTRAINT wallet_entry_kind_check,
    DROP CONSTRAINT wallet_entry_check,
    ADD CONSTRAINT wallet_entry_referral_kind_key UNIQUE (referred_phone, kind),
    ADD CONSTRAINT wallet_entry_kind_amount_check CHECK (
        (kind = 'PAYMENT' AND amount < 0 AND registration_id IS NOT NULL AND referred_phone IS NULL)
        OR (kind = 'REFUND' AND amount > 0 AND registration_id IS NOT NULL AND referred_phone IS NULL)
        OR (kind = 'REFERRAL_SIGNUP' AND amount = 50000 AND registration_id IS NULL
            AND referred_phone IS NOT NULL AND owner = referred_phone)
        OR (kind = 'REFERRAL_SUCCESS' AND amount = 100000 AND registration_id IS NOT NULL
            AND referred_phone IS NOT NULL AND owner <> referred_phone)
    );
