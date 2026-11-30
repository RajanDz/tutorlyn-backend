package com.tutorlyn.tutorlyn.shared.errors;

import lombok.Getter;

import java.util.IllegalFormatException;

@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCode error;

    public BusinessException(ErrorCode error, Object... args) {
        super(formatMessage(error, args));
        this.error = error;
    }

    private static String formatMessage(ErrorCode error, Object... args) {
        try {
            return String.format(error.messageTemplate(), args);
        } catch (IllegalFormatException ex) {
            return error.messageTemplate();
        }
    }
}
