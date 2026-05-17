package com.campusops.shared.exception;

public class TenantAccessDeniedException extends BusinessException {

    public TenantAccessDeniedException(String message) {
        super(ErrorCode.TENANT_ACCESS_DENIED, message);
    }
}
