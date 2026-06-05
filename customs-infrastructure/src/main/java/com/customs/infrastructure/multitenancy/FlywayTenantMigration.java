package com.customs.infrastructure.multitenancy;

import com.customs.domain.tenant.entity.Tenant;
import com.customs.domain.tenant.repository.TenantRepository;
import org.flywaydb.core.Flyway;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@Service
public class FlywayTenantMigration {

    private final DataSource dataSource;
    private final TenantRepository tenantRepository;

    public FlywayTenantMigration(DataSource dataSource, TenantRepository tenantRepository) {
        this.dataSource = dataSource;
        this.tenantRepository = tenantRepository;
    }

    public void migrateCommonSchema() {
        Flyway.configure()
                .dataSource(dataSource)
                .schemas("public")
                .locations("classpath:db/migration/common")
                .baselineOnMigrate(true)
                .load()
                .migrate();
    }

    public void migrateTenant(String tenantCode) {
        String schemaName = "tenant_" + tenantCode;
        Flyway.configure()
                .dataSource(dataSource)
                .schemas(schemaName)
                .locations("classpath:db/migration/tenant")
                .baselineOnMigrate(true)
                .load()
                .migrate();
    }

    public void migrateAllTenants() {
        migrateCommonSchema();
        tenantRepository.findAllActive().forEach(t -> migrateTenant(t.getCode()));
    }

    public void onboardTenant(String tenantCode) throws SQLException {
        String schemaName = "tenant_" + tenantCode;
        try (Connection conn = dataSource.getConnection()) {
            conn.createStatement().execute("CREATE SCHEMA IF NOT EXISTS " + schemaName);
        }
        migrateTenant(tenantCode);
    }
}
