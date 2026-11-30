package com.tutorlyn.tutorlyn.exception;

import com.tutorlyn.tutorlyn.auth.AuthError;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.shared.errors.CommonError;
import com.tutorlyn.tutorlyn.shared.errors.ErrorCode;
import com.tutorlyn.tutorlyn.shared.errors.ErrorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final String ERROR_CODE = "errorCode";
    private static final String TYPE_PREFIX = "urn:tutorlyn:error:";

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusiness(BusinessException ex) {
        ErrorCode error = ex.getError();
        HttpStatus status = toStatus(error.type());

        if (status.is5xxServerError()) {
            log.error("Business failure [{}]: {}", error.code(), ex.getMessage(), ex);
            return problem(status, error, CommonError.UNEXPECTED.messageTemplate());
        }

        log.debug("Business error [{}]: {}", error.code(), ex.getMessage());
        return problem(status, error, ex.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex) {
        log.debug("Authentication failed: {}", ex.getMessage());
        return problem(AuthError.INVALID_CREDENTIALS);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        // Thrown by @PreAuthorize inside controllers/services; without this the catch-all below would return 500.
        log.debug("Access denied: {}", ex.getMessage());
        return problem(AuthError.ACCESS_DENIED);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return problem(CommonError.UNEXPECTED);
    }

    /**
     * Every Spring MVC exception handled by {@link ResponseEntityExceptionHandler} passes through here,
     * so this is the single place where they get an errorCode.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {

        // For most exceptions the parent passes body == null and only builds the ProblemDetail later,
        // so build it here (same way the parent does) to be able to enrich it.
        if (body == null && ex instanceof ErrorResponse errorResponse) {
            body = errorResponse.updateAndGetBody(getMessageSource(), LocaleContextHolder.getLocale());
        }

        if (body instanceof ProblemDetail pd) {
            if (ex instanceof MethodArgumentNotValidException validationEx) {
                enrich(pd, CommonError.VALIDATION_FAILED.code());
                pd.setDetail(CommonError.VALIDATION_FAILED.messageTemplate());
                pd.setProperty("errors", fieldErrors(validationEx));
            } else if (ex instanceof HandlerMethodValidationException) {
                enrich(pd, CommonError.VALIDATION_FAILED.code());
            } else if (ex instanceof HttpMessageNotReadableException) {
                enrich(pd, CommonError.MALFORMED_REQUEST.code());
                pd.setDetail(CommonError.MALFORMED_REQUEST.messageTemplate());
            } else if (statusCode.is5xxServerError()) {
                log.error("Spring MVC server error", ex);
                enrich(pd, CommonError.UNEXPECTED.code());
            } else {
                enrich(pd, codeFromStatus(statusCode));
            }
        }

        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    private static ProblemDetail problem(ErrorCode error) {
        return problem(toStatus(error.type()), error, error.messageTemplate());
    }

    private static ProblemDetail problem(HttpStatus status, ErrorCode error, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(status.getReasonPhrase());
        enrich(pd, error.code());
        return pd;
    }

    private static void enrich(ProblemDetail pd, String code) {
        pd.setType(URI.create(TYPE_PREFIX + code));
        pd.setProperty(ERROR_CODE, code);
    }

    private static HttpStatus toStatus(ErrorType type) {
        return switch (type) {
            case VALIDATION -> HttpStatus.BAD_REQUEST;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case TOO_MANY_REQUESTS -> HttpStatus.TOO_MANY_REQUESTS;
            case FAILURE -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    private static String codeFromStatus(HttpStatusCode statusCode) {
        HttpStatus status = HttpStatus.resolve(statusCode.value());
        if (status == null) {
            return "Request.Failed";
        }
        String pascalCase = Arrays.stream(status.name().split("_"))
                .map(part -> part.charAt(0) + part.substring(1).toLowerCase())
                .collect(Collectors.joining());
        return "Request." + pascalCase;
    }

    private static Map<String, List<String>> fieldErrors(MethodArgumentNotValidException ex) {
        return ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.groupingBy(
                        FieldError::getField,
                        Collectors.mapping(
                                fieldError -> fieldError.getDefaultMessage() == null ? "is invalid" : fieldError.getDefaultMessage(),
                                Collectors.toList())));
    }
}
