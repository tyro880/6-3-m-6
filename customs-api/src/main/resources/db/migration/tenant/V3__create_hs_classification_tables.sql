-- HS code classification results with human review workflow
CREATE TABLE hs_classification_results (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_goods_id    UUID REFERENCES declaration_goods(id),
    request_description     TEXT NOT NULL,
    request_description_en  TEXT,
    category_hint           VARCHAR(100),
    review_status           VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    selected_hs_code        VARCHAR(13),
    selected_confidence     NUMERIC(5,4),
    reviewed_by             UUID,
    reviewed_at             TIMESTAMP,
    model_version           VARCHAR(50),
    candidates              JSONB NOT NULL,
    created_at              TIMESTAMP DEFAULT NOW(),
    updated_at              TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_hs_classification_review_status ON hs_classification_results(review_status);
CREATE INDEX idx_hs_classification_goods ON hs_classification_results(declaration_goods_id);
