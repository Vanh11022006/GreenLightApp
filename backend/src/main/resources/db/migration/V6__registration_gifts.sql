CREATE TABLE registration_gift (
    registration_id text PRIMARY KEY REFERENCES registration(id),
    recipient varchar(10) NOT NULL REFERENCES account(phone),
    message text NOT NULL DEFAULT '' CHECK (char_length(message) <= 2000),
    send_at timestamptz,
    opened_at timestamptz
);
CREATE INDEX registration_gift_recipient_idx ON registration_gift(recipient, registration_id);
