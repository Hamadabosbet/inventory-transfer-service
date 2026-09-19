CREATE TABLE characters (
                            id          VARCHAR(64) PRIMARY KEY,
                            name        VARCHAR(255) NOT NULL,
                            created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);


CREATE TABLE items (
                       id          VARCHAR(64) PRIMARY KEY,
                       name        VARCHAR(255) NOT NULL,
                       owner_id    VARCHAR(64) NOT NULL REFERENCES characters (id),
                       version     BIGINT NOT NULL DEFAULT 0,
                       created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_items_owner_id ON items (owner_id);

CREATE TABLE transfers (
                           id                 VARCHAR(64) PRIMARY KEY,
                           item_id            VARCHAR(64) NOT NULL,
                           from_character_id  VARCHAR(64) NOT NULL,
                           to_character_id    VARCHAR(64) NOT NULL,
                           status             VARCHAR(32) NOT NULL,
                           created_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_transfers_item_id ON transfers (item_id);

-- Backs the Idempotency-Key header on POST /transfers: one row per key,
-- storing a hash of the original request body plus the response we returned,
-- so a retried request with the same key can be answered without re-executing.
CREATE TABLE idempotency_keys (
                                  idempotency_key  VARCHAR(128) PRIMARY KEY,
                                  request_hash     VARCHAR(64) NOT NULL,
                                  response_body    TEXT NOT NULL,
                                  created_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);