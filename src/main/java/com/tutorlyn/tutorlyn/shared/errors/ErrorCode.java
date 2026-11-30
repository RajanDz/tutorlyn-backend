package com.tutorlyn.tutorlyn.shared.errors;

public interface ErrorCode {
    String code();
    ErrorType type();
    String messageTemplate();
}
