package com.tutorlyn.tutorlyn.user;

import com.tutorlyn.tutorlyn.shared.errors.ErrorCode;
import com.tutorlyn.tutorlyn.shared.errors.ErrorType;

public enum UserError implements ErrorCode {
    NOT_FOUND("User.NotFound", ErrorType.NOT_FOUND, "User not found"),
    NOT_FOUND_BY_ID("User.NotFound", ErrorType.NOT_FOUND, "User with identifier '%s' is not found"),
    NOT_FOUND_BY_USERNAME("User.NotFound", ErrorType.NOT_FOUND, "User with username '%s' is not found"),
    USERNAME_ALREADY_EXISTS("User.UsernameAlreadyExists", ErrorType.CONFLICT, "Username '%s' is taken"),
    EMAIL_ALREADY_EXISTS("User.EmailAlreadyExists", ErrorType.CONFLICT, "Email '%s' is taken");

    private final String code;
    private final ErrorType type;
    private final String messageTemplate;

    UserError(String code, ErrorType type, String messageTemplate) {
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
