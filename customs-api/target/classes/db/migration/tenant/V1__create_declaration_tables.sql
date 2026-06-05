-- Tenant schema: declaration tables
CREATE TABLE declarations (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_no      VARCHAR(50) UNIQUE NOT NULL,
    status              VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    purchase_order_id   UUID,
    customs_code        VARCHAR(10),
    port_code           VARCHAR(10),
    ie_flag             VARCHAR(1),
    trade_mode          VARCHAR(10),
    transport_mode      VARCHAR(5),
    shipper_name        VARCHAR(200),
    consignee_name      VARCHAR(200),
    consignee_code      VARCHAR(50),
    agent_code          VARCHAR(50),
    agent_name          VARCHAR(200),
    declare_date        DATE,
    total_value         NUMERIC(18,4),
    currency            VARCHAR(3) DEFAULT 'CNY',
    total_duty          NUMERIC(18,4),
    total_tax           NUMERIC(18,4),
    total_weight_gross  NUMERIC(14,4),
    total_weight_net    NUMERIC(14,4),
    total_packages      INTEGER,
    submitted_at        TIMESTAMP,
    accepted_at         TIMESTAMP,
    released_at         TIMESTAMP,
    customs_response_id VARCHAR(100),
    version             INTEGER DEFAULT 0,
    created_by          UUID NOT NULL,
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW()
);

CREATE TABLE declaration_goods (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_id      UUID REFERENCES declarations(id) ON DELETE CASCADE,
    goods_no            INTEGER NOT NULL,
    sku                 VARCHAR(100),
    item_name           VARCHAR(500) NOT NULL,
    item_name_en        VARCHAR(500),
    hs_code             VARCHAR(13) NOT NULL,
    specification       VARCHAR(500),
    quantity            NUMERIC(14,4) NOT NULL,
    unit                VARCHAR(10) NOT NULL,
    unit_price          NUMERIC(18,6) NOT NULL,
    total_price         NUMERIC(18,4) NOT NULL,
    currency            VARCHAR(3) DEFAULT 'CNY',
    origin_country      VARCHAR(3),
    duty_rate           NUMERIC(8,4),
    duty_amount         NUMERIC(18,4),
    tax_rate            NUMERIC(8,4),
    tax_amount          NUMERIC(18,4),
    weight_gross        NUMERIC(14,4),
    weight_net          NUMERIC(14,4),
    outbound_order_id   UUID,
    outbound_line_id    UUID,
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW(),
    UNIQUE (declaration_id, goods_no)
);

CREATE TABLE declaration_packages (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_id      UUID REFERENCES declarations(id) ON DELETE CASCADE,
    goods_id            UUID REFERENCES declaration_goods(id),
    package_no          INTEGER NOT NULL,
    package_type        VARCHAR(10),
    quantity            INTEGER,
    weight              NUMERIC(14,4),
    dimensions          VARCHAR(100),
    created_at          TIMESTAMP DEFAULT NOW()
);

CREATE TABLE declaration_documents (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_id      UUID REFERENCES declarations(id) ON DELETE CASCADE,
    doc_type            VARCHAR(20) NOT NULL,
    doc_no              VARCHAR(100),
    file_path           VARCHAR(500),
    file_name           VARCHAR(200),
    uploaded_at         TIMESTAMP DEFAULT NOW()
);

CREATE INDEX idx_declarations_status ON declarations(status);
CREATE INDEX idx_declarations_declare_date ON declarations(declare_date);
CREATE INDEX idx_declaration_goods_hs ON declaration_goods(hs_code);
