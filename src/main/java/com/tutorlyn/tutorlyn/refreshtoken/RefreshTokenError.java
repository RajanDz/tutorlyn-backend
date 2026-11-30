package com.tutorlyn.tutorlyn.refreshtoken;

import com.tutorlyn.tutorlyn.shared.errors.ErrorCode;
import com.tutorlyn.tutorlyn.shared.errors.ErrorType;

public enum RefreshTokenError implements ErrorCode {
    MISSING("RefreshToken.Missing", ErrorType.UNAUTHORIZED, "Refresh token is missing"),
    INVALID("RefreshToken.Invalid", ErrorType.UNAUTHORIZED, "Refresh token is invalid"),
    REVOKED("RefreshToken.Revoked", ErrorType.UNAUTHORIZED, "Refresh token has been revoked"),
    EXPIRED("RefreshToken.Expired", ErrorType.UNAUTHORIZED, "Refresh token has expired");

    private final String code;
    private final ErrorType type;
    private final String messageTemplate;

    RefreshTokenError(String code, ErrorType type, String messageTemplate) {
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
