CREATE TABLE account (
    phone varchar(10) PRIMARY KEY,
    name text NOT NULL,
    password_hash text NOT NULL,
    email text NOT NULL DEFAULT '',
    address text NOT NULL DEFAULT '',
    role text NOT NULL CHECK (role IN ('user', 'admin')),
    company text,
    tax_code text,
    balance bigint NOT NULL DEFAULT 10000000 CHECK (balance >= 0)
);
CREATE TABLE session_token (
    token_hash varchar(64) PRIMARY KEY,
    phone varchar(10) NOT NULL REFERENCES account(phone),
    expires_at timestamptz NOT NULL
);
CREATE INDEX session_phone_idx ON session_token(phone);
CREATE TABLE otp_challenge (
    phone varchar(10) NOT NULL,
    purpose text NOT NULL CHECK (purpose IN ('register', 'reset')),
    expires_at timestamptz NOT NULL,
    name text,
    password_hash text,
    company text,
    tax_code text,
    PRIMARY KEY (phone, purpose)
);
CREATE TABLE project (
    id text PRIMARY KEY,
    title text NOT NULL,
    address text NOT NULL,
    description text NOT NULL,
    image text NOT NULL,
    area integer NOT NULL CHECK (area > 0),
    lat double precision NOT NULL,
    lng double precision NOT NULL,
    hidden boolean NOT NULL DEFAULT false
);
CREATE TABLE tree_species (
    id text PRIMARY KEY,
    name text NOT NULL,
    price integer NOT NULL CHECK (price > 0),
    description text NOT NULL
);
CREATE TABLE tree_pack (
    id text PRIMARY KEY,
    project_id text NOT NULL REFERENCES project(id),
    title text NOT NULL,
    trees integer NOT NULL CHECK (trees BETWEEN 1 AND 100),
    sale integer NOT NULL CHECK (sale BETWEEN 0 AND 99),
    max integer NOT NULL CHECK (max BETWEEN 1 AND 100),
    hidden boolean NOT NULL DEFAULT false
);
CREATE INDEX pack_project_idx ON tree_pack(project_id);
CREATE TABLE registration (
    id text PRIMARY KEY,
    owner varchar(10) NOT NULL REFERENCES account(phone),
    project_id text NOT NULL REFERENCES project(id),
    project text NOT NULL,
    tree text NOT NULL,
    packs text NOT NULL,
    package_count integer NOT NULL CHECK (package_count > 0),
    count integer NOT NULL CHECK (count > 0),
    total bigint NOT NULL CHECK (total > 0),
    status text NOT NULL DEFAULT 'UNPAID' CHECK (status IN ('UNPAID','PENDING','APPROVED','REJECTED','COMPLETED')),
    signed boolean NOT NULL DEFAULT false,
    rejection_reason text,
    created_at timestamptz NOT NULL DEFAULT now(),
    CHECK ((status = 'REJECTED') = (rejection_reason IS NOT NULL))
);
CREATE INDEX registration_owner_idx ON registration(owner, created_at DESC);
CREATE TABLE registration_pack (
    registration_id text NOT NULL REFERENCES registration(id),
    pack_id text NOT NULL REFERENCES tree_pack(id),
    title text NOT NULL,
    quantity integer NOT NULL CHECK (quantity > 0),
    trees_per_pack integer NOT NULL CHECK (trees_per_pack > 0),
    unit_tree_price integer NOT NULL CHECK (unit_tree_price > 0),
    discount integer NOT NULL CHECK (discount BETWEEN 0 AND 99),
    PRIMARY KEY (registration_id, pack_id)
);
CREATE TABLE wallet_entry (
    id text PRIMARY KEY,
    registration_id text NOT NULL REFERENCES registration(id),
    owner varchar(10) NOT NULL REFERENCES account(phone),
    kind text NOT NULL CHECK (kind IN ('PAYMENT','REFUND')),
    amount bigint NOT NULL,
    balance bigint NOT NULL CHECK (balance >= 0),
    created_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    UNIQUE (registration_id, kind),
    CHECK ((kind = 'PAYMENT' AND amount < 0) OR (kind = 'REFUND' AND amount > 0))
);
CREATE INDEX wallet_owner_idx ON wallet_entry(owner, created_at DESC);
