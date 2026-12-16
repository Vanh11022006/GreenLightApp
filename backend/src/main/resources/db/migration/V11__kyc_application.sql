CREATE TABLE kyc_application (
    phone varchar(10) PRIMARY KEY REFERENCES account(phone) ON DELETE CASCADE,
    name text NOT NULL,
    email text NOT NULL,
    address text NOT NULL,
    citizen_id text NOT NULL,
    birthday text NOT NULL,
    issue_by text NOT NULL,
    sex integer NOT NULL CHECK (sex IN (0, 1)),
    front_image text NOT NULL,
    back_image text NOT NULL
);
