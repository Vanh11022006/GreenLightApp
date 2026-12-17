ALTER TABLE account ALTER COLUMN balance SET DEFAULT 0;

ALTER TABLE registration DROP CONSTRAINT registration_total_check;
ALTER TABLE registration ADD CONSTRAINT registration_total_check
    CHECK (total > 0 OR (total = 0 AND seed_cost IS NOT NULL AND status <> 'UNPAID'));

ALTER TABLE tree_species DROP CONSTRAINT tree_species_price_check;
ALTER TABLE tree_species ADD CONSTRAINT tree_species_price_check CHECK (price >= 0);

ALTER TABLE registration_pack DROP CONSTRAINT registration_pack_unit_tree_price_check;
ALTER TABLE registration_pack ADD CONSTRAINT registration_pack_unit_tree_price_check CHECK (unit_tree_price >= 0);

ALTER TABLE wallet_entry DROP CONSTRAINT wallet_entry_withdrawal_bank_check;
ALTER TABLE wallet_entry ADD CONSTRAINT wallet_entry_withdrawal_bank_check
    CHECK (kind = 'WITHDRAWAL' OR withdrawal_bank_id IS NULL);
