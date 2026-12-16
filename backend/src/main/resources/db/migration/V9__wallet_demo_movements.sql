ALTER TABLE wallet_entry
    ADD COLUMN withdrawal_bank_id uuid,
    DROP CONSTRAINT wallet_entry_kind_amount_check,
    ADD CONSTRAINT wallet_entry_kind_amount_check CHECK (
        (kind = 'PAYMENT' AND amount < 0 AND registration_id IS NOT NULL AND referred_phone IS NULL)
        OR (kind = 'REFUND' AND amount > 0 AND registration_id IS NOT NULL AND referred_phone IS NULL)
        OR (kind = 'REFERRAL_SIGNUP' AND amount = 50000 AND registration_id IS NULL
            AND referred_phone IS NOT NULL AND owner = referred_phone)
        OR (kind = 'REFERRAL_SUCCESS' AND amount = 100000 AND registration_id IS NOT NULL
            AND referred_phone IS NOT NULL AND owner <> referred_phone)
        OR (kind = 'DEPOSIT' AND amount > 0 AND registration_id IS NULL AND referred_phone IS NULL)
        OR (kind = 'WITHDRAWAL' AND amount < 0 AND registration_id IS NULL AND referred_phone IS NULL)
    ),
    ADD CONSTRAINT wallet_entry_withdrawal_bank_check CHECK (
        (kind = 'WITHDRAWAL') = (withdrawal_bank_id IS NOT NULL)
    );
