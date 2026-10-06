-- Accounts now authenticate locally. password_hash is a bcrypt hash and stays NULL until an
-- administrator (or the bootstrap admin configuration) sets a temporary password; a user
-- with a NULL hash simply cannot sign in. must_change_password forces a new password at the
-- next sign-in.
ALTER TABLE users
    ADD COLUMN password_hash VARCHAR(100),
    ADD COLUMN must_change_password BOOLEAN NOT NULL DEFAULT FALSE;
