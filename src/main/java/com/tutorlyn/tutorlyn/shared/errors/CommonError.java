package com.tutorlyn.tutorlyn.shared.errors;

public enum CommonError implements ErrorCode {
    VALIDATION_FAILED("Request.ValidationFailed", ErrorType.VALIDATION, "One or more fields are invalid"),
    MALFORMED_REQUEST("Request.Malformed", ErrorType.VALIDATION, "Request body is missing or malformed"),
    UNEXPECTED("Server.UnexpectedError", ErrorType.FAILURE, "An unexpected error occurred");

    private final String code;
    private final ErrorType type;
    private final String messageTemplate;

    CommonError(String code, ErrorType type, String messageTemplate) {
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
