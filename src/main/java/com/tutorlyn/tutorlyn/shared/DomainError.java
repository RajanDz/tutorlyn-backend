package com.tutorlyn.tutorlyn.shared;

public record DomainError(String code, String message, ErrorType type) {
    public DomainError {
        if (code == null || code.isBlank())
            throw new IllegalArgumentException("Error code cannot be empty");
        if (message == null || message.isBlank())
            throw new IllegalArgumentException("Error message cannot be empty");
        if (type == null) type = ErrorType.FAILURE;
    }

    public DomainError(String code, String message) {  
        this(code, message, ErrorType.FAILURE);
    }
}
