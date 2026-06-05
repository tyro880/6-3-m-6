package com.customs.common.exception;

public class TenantNotFoundException extends BusinessException {

    public TenantNotFoundException(String tenantId) {
        super(404, "Tenant not found: " + tenantId);
    }
}
