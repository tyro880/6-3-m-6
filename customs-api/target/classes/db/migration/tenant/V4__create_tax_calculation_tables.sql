-- RCEP rules table for preferential tariff determination
CREATE TABLE rcep_rules (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hs_code_prefix      VARCHAR(10) NOT NULL,
    origin_country      VARCHAR(3) NOT NULL,
    destination_country VARCHAR(3) NOT NULL DEFAULT 'CN',
    preferential_rate   NUMERIC(8,4) NOT NULL,
    mfn_rate            NUMERIC(8,4),
    rule_of_origin      VARCHAR(500),
    effective_date      DATE NOT NULL,
    expiry_date         DATE,
    rcep_annex          VARCHAR(50),
    is_active           BOOLEAN DEFAULT TRUE,
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW(),
    UNIQUE (hs_code_prefix, origin_country, destination_country, effective_date)
);

CREATE INDEX idx_rcep_rules_hs_origin ON rcep_rules(hs_code_prefix, origin_country);
CREATE INDEX idx_rcep_rules_active ON rcep_rules(is_active, effective_date);

-- Tax calculation records
CREATE TABLE tax_calculation_records (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_goods_id    UUID REFERENCES declaration_goods(id),
    hs_code                 VARCHAR(13) NOT NULL,
    origin_country          VARCHAR(3) NOT NULL,
    destination_country     VARCHAR(3) NOT NULL DEFAULT 'CN',
    goods_value             NUMERIC(18,4) NOT NULL,
    goods_currency          VARCHAR(3) NOT NULL,
    exchange_rate           NUMERIC(12,6) NOT NULL,
    goods_value_cny         NUMERIC(18,4) NOT NULL,
    mfn_duty_rate           NUMERIC(8,4),
    rcep_applicable         BOOLEAN DEFAULT FALSE,
    applied_duty_rate       NUMERIC(8,4) NOT NULL,
    duty_amount             NUMERIC(18,4) NOT NULL,
    vat_rate                NUMERIC(8,4) NOT NULL DEFAULT 0.13,
    vat_amount              NUMERIC(18,4) NOT NULL,
    consumption_tax_rate    NUMERIC(8,4) DEFAULT 0,
    consumption_tax_amount  NUMERIC(18,4) DEFAULT 0,
    total_tax               NUMERIC(18,4) NOT NULL,
    calculation_date        DATE NOT NULL,
    rcep_rule_id            UUID REFERENCES rcep_rules(id),
    created_at              TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_tax_calc_goods ON tax_calculation_records(declaration_goods_id);
