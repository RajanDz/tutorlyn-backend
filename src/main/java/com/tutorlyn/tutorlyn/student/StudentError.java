package com.tutorlyn.tutorlyn.student;

import com.tutorlyn.tutorlyn.shared.errors.ErrorCode;
import com.tutorlyn.tutorlyn.shared.errors.ErrorType;

public enum StudentError implements ErrorCode {
    NOT_FOUND("Student.NotFound", ErrorType.NOT_FOUND, "Student not found");

    private final String code;
    private final ErrorType type;
    private final String messageTemplate;

    StudentError(String code, ErrorType type, String messageTemplate) {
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
