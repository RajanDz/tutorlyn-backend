package com.tutorlyn.tutorlyn.role;

import com.tutorlyn.tutorlyn.shared.errors.ErrorCode;
import com.tutorlyn.tutorlyn.shared.errors.ErrorType;

public enum RoleError implements ErrorCode {
    // FAILURE (500): roles are seeded data, a missing role is a server misconfiguration, not a client error.
    NOT_FOUND("Role.NotFound", ErrorType.FAILURE, "Role '%s' not found");

    private final String code;
    private final ErrorType type;
    private final String messageTemplate;

    RoleError(String code, ErrorType type, String messageTemplate) {
        this.code = code;
        this.type = type;
        this.messageTemplate = messageTemplate;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public ErrorType type() {
        return type;
    }

    @Override
    public String messageTemplate() {
        return messageTemplate;
    }
}
