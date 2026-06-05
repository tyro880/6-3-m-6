-- Common schema: tenant management tables
CREATE TABLE IF NOT EXISTS tenants (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code            VARCHAR(50) UNIQUE NOT NULL,
    name            VARCHAR(200) NOT NULL,
    subdomain       VARCHAR(100) UNIQUE,
    schema_name     VARCHAR(100) UNIQUE NOT NULL,
    status          VARCHAR(20) DEFAULT 'ACTIVE',
    created_at      TIMESTAMP DEFAULT NOW(),
    updated_at      TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS tenant_users (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id       UUID REFERENCES tenants(id),
    username        VARCHAR(100) NOT NULL,
    password_hash   VARCHAR(256) NOT NULL,
    roles           TEXT[],
    created_at      TIMESTAMP DEFAULT NOW()
);
