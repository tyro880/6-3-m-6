-- Blockchain evidence storage for declaration milestones
CREATE TABLE blockchain_evidences (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_id      UUID REFERENCES declarations(id) NOT NULL,
    event_type          VARCHAR(30) NOT NULL,
    data_hash           VARCHAR(66) NOT NULL,
    raw_data_snapshot   JSONB,
    tx_hash             VARCHAR(66),
    block_number        BIGINT,
    chain_timestamp     TIMESTAMP,
    contract_address    VARCHAR(42),
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    retry_count         INTEGER DEFAULT 0,
    error_message       TEXT,
    created_at          TIMESTAMP DEFAULT NOW(),
    confirmed_at        TIMESTAMP
);

CREATE INDEX idx_blockchain_evidence_declaration ON blockchain_evidences(declaration_id);
CREATE INDEX idx_blockchain_evidence_event ON blockchain_evidences(event_type);
CREATE INDEX idx_blockchain_evidence_tx ON blockchain_evidences(tx_hash);
CREATE INDEX idx_blockchain_evidence_status ON blockchain_evidences(status);
