-- create_idempotency_keys: applied once by orbel migrate, in a transaction.
CREATE TABLE idempotency_keys (
  id VARCHAR(64) PRIMARY KEY,
  fingerprint VARCHAR(64) NOT NULL,
  owner VARCHAR(32) NOT NULL,
  response TEXT NOT NULL,
  expires_at BIGINT NOT NULL
);
CREATE INDEX idempotency_keys_expires_at ON idempotency_keys (expires_at);
