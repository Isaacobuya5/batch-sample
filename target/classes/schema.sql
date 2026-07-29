-- STEP 2: our own table (Spring Batch creates its BATCH_* tables itself)
CREATE TABLE IF NOT EXISTS ledger_entry (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    reference  VARCHAR(64)    NOT NULL UNIQUE,
    msisdn     VARCHAR(20)    NOT NULL,
    amount     DECIMAL(15,2)  NOT NULL,
    status     VARCHAR(20)    NOT NULL,
    posted_at  TIMESTAMP      NOT NULL
);
