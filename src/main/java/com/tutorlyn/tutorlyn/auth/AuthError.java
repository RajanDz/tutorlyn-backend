package com.tutorlyn.tutorlyn.auth;

import com.tutorlyn.tutorlyn.shared.errors.ErrorCode;
import com.tutorlyn.tutorlyn.shared.errors.ErrorType;

public enum AuthError implements ErrorCode {
    INVALID_CREDENTIALS("Auth.InvalidCredentials", ErrorType.UNAUTHORIZED, "Invalid username or password"),
    UNAUTHENTICATED("Auth.Unauthenticated", ErrorType.UNAUTHORIZED, "Authentication is required to access this resource"),
    ACCESS_DENIED("Auth.AccessDenied", ErrorType.FORBIDDEN, "You do not have permission to access this resource");

    private final String code;
    private final ErrorType type;
    private final String messageTemplate;

    AuthError(String code, ErrorType type, String messageTemplate) {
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
