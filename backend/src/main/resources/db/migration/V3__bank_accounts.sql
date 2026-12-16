CREATE TABLE bank_catalog (
    code text PRIMARY KEY,
    name text NOT NULL
);
INSERT INTO bank_catalog VALUES
    ('VCB','Vietcombank'), ('TCB','Techcombank'), ('MB','MB Bank'),
    ('BIDV','BIDV'), ('VTB','VietinBank'), ('AGR','Agribank'), ('ACB','ACB'),
    ('VPB','VPBank'), ('TPB','TPBank'), ('STB','Sacombank'), ('HDB','HDBank'), ('VIB','VIB');

CREATE TABLE user_bank_account (
    id uuid PRIMARY KEY,
    owner varchar(10) NOT NULL REFERENCES account(phone),
    bank_code text NOT NULL REFERENCES bank_catalog(code),
    account_number text NOT NULL CHECK (account_number ~ '^[0-9]{6,20}$'),
    account_holder text NOT NULL CHECK (char_length(btrim(account_holder)) BETWEEN 2 AND 100),
    is_default boolean NOT NULL DEFAULT false,
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    UNIQUE (owner, bank_code, account_number)
);
CREATE UNIQUE INDEX user_bank_account_default_idx ON user_bank_account(owner) WHERE is_default;
