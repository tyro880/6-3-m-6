-- Tenant schema: purchase order tables
CREATE TABLE purchase_orders (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    po_number           VARCHAR(50) UNIQUE NOT NULL,
    supplier_id         UUID,
    supplier_name       VARCHAR(200),
    supplier_country    VARCHAR(3),
    order_date          DATE,
    total_value         NUMERIC(18,4),
    currency            VARCHAR(3) DEFAULT 'USD',
    status              VARCHAR(20) DEFAULT 'PENDING',
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW()
);

CREATE TABLE purchase_order_lines (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    purchase_order_id   UUID REFERENCES purchase_orders(id) ON DELETE CASCADE,
    line_no             INTEGER NOT NULL,
    sku                 VARCHAR(100),
    product_name        VARCHAR(500) NOT NULL,
    hs_code             VARCHAR(13),
    quantity            NUMERIC(14,4) NOT NULL,
    unit                VARCHAR(10),
    unit_price          NUMERIC(18,6) NOT NULL,
    total_price         NUMERIC(18,4) NOT NULL,
    origin_country      VARCHAR(3),
    weight_per_unit     NUMERIC(10,4),
    created_at          TIMESTAMP DEFAULT NOW()
);

-- Tenant schema: warehouse tables
CREATE TABLE outbound_orders (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    outbound_no         VARCHAR(50) UNIQUE NOT NULL,
    warehouse_code      VARCHAR(20),
    declaration_id      UUID,
    status              VARCHAR(20) DEFAULT 'PENDING',
    total_weight        NUMERIC(14,4),
    total_packages      INTEGER,
    shipped_at          TIMESTAMP,
    created_at          TIMESTAMP DEFAULT NOW(),
    updated_at          TIMESTAMP DEFAULT NOW()
);

CREATE TABLE outbound_order_lines (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    outbound_order_id   UUID REFERENCES outbound_orders(id) ON DELETE CASCADE,
    line_no             INTEGER NOT NULL,
    sku                 VARCHAR(100) NOT NULL,
    product_name        VARCHAR(500),
    quantity            NUMERIC(14,4) NOT NULL,
    weight_gross        NUMERIC(14,4),
    weight_net          NUMERIC(14,4),
    package_type        VARCHAR(10),
    package_qty         INTEGER,
    dimensions          VARCHAR(100),
    created_at          TIMESTAMP DEFAULT NOW()
);

-- Tenant schema: finance tables
CREATE TABLE duty_records (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    declaration_id      UUID REFERENCES declarations(id),
    total_duty          NUMERIC(18,4),
    total_tax           NUMERIC(18,4),
    allocation_type     VARCHAR(20),
    allocated           BOOLEAN DEFAULT FALSE,
    payment_status      VARCHAR(20) DEFAULT 'PENDING',
    paid_at             TIMESTAMP,
    created_at          TIMESTAMP DEFAULT NOW()
);

CREATE TABLE duty_allocations (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    duty_record_id      UUID REFERENCES duty_records(id),
    goods_id            UUID REFERENCES declaration_goods(id),
    allocated_duty      NUMERIC(18,4),
    allocated_tax       NUMERIC(18,4),
    allocation_ratio    NUMERIC(8,6),
    created_at          TIMESTAMP DEFAULT NOW()
);

-- Tenant schema: audit tables
CREATE TABLE audit_logs (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type         VARCHAR(100) NOT NULL,
    entity_id           UUID NOT NULL,
    action              VARCHAR(20) NOT NULL,
    field_name          VARCHAR(100),
    old_value           TEXT,
    new_value           TEXT,
    change_set          JSONB,
    user_id             UUID NOT NULL,
    user_name           VARCHAR(100),
    ip_address          VARCHAR(50),
    timestamp           TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_audit_user ON audit_logs(user_id);
