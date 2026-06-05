-- RCEP origin certificate records for verification
CREATE TABLE rcep_origin_certificates (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_goods_id    UUID REFERENCES declaration_goods(id),
    certificate_no          VARCHAR(50) NOT NULL,
    issuing_country         VARCHAR(3) NOT NULL,
    issuing_authority       VARCHAR(200),
    issue_date              DATE NOT NULL,
    expiry_date             DATE,
    exporter_name           VARCHAR(300),
    producer_name           VARCHAR(300),
    hs_code                 VARCHAR(13) NOT NULL,
    origin_criterion        VARCHAR(20) NOT NULL,
    fob_value               NUMERIC(18,4),
    non_originating_value   NUMERIC(18,4),
    rvc_percentage          NUMERIC(8,4),
    rvc_method              VARCHAR(20),
    verification_status     VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    verification_notes      TEXT,
    verified_by             UUID,
    verified_at             TIMESTAMP,
    created_at              TIMESTAMP DEFAULT NOW(),
    updated_at              TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_origin_cert_goods ON rcep_origin_certificates(declaration_goods_id);
CREATE INDEX idx_origin_cert_no ON rcep_origin_certificates(certificate_no);
CREATE INDEX idx_origin_cert_status ON rcep_origin_certificates(verification_status);
