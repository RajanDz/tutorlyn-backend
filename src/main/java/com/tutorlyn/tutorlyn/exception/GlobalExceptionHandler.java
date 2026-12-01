package com.tutorlyn.tutorlyn.exception;

import com.tutorlyn.tutorlyn.auth.AuthError;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import com.tutorlyn.tutorlyn.shared.errors.CommonError;
import com.tutorlyn.tutorlyn.shared.errors.ErrorCode;
import com.tutorlyn.tutorlyn.shared.errors.ErrorType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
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

    // ------------------------------------------------------------------
    // Our own exceptions
    // ------------------------------------------------------------------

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
        log.debug("Access denied: {}", ex.getMessage());
        return problem(AuthError.ACCESS_DENIED);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return problem(CommonError.UNEXPECTED);
    }

    @ExceptionHandler(InternalAuthenticationServiceException.class)
    public ProblemDetail handleInternalAuthentication(InternalAuthenticationServiceException ex){
        log.error("Internal authentication error", ex);
        return problem(CommonError.UNEXPECTED);
    }
    // ------------------------------------------------------------------
    // Spring MVC exceptions: overrides of ResponseEntityExceptionHandler
    // ------------------------------------------------------------------

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = ex.getBody();
        problem.setDetail(CommonError.VALIDATION_FAILED.messageTemplate());
        problem.setProperty("errors", fieldErrors(ex));
        enrich(problem, CommonError.VALIDATION_FAILED.code());

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = ex.getBody();
        enrich(problem, CommonError.VALIDATION_FAILED.code());

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, CommonError.MALFORMED_REQUEST.messageTemplate());
        enrich(problem, CommonError.MALFORMED_REQUEST.code());

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    /**
     * Fallback: every handler of the base class ends up here (404, 405, 415...).
     * Adds an errorCode derived from the status, unless one of the overrides above already set it.
     */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode statusCode, WebRequest request) {

        ProblemDetail problem = toProblemDetail(ex, body);

        if (problem != null && !hasErrorCode(problem)) {
            String code = statusCode.is5xxServerError()
                    ? CommonError.UNEXPECTED.code()
                    : codeFromStatus(statusCode);

            enrich(problem, code);
        }

        if (statusCode.is5xxServerError()) {
            log.error("Spring MVC server error", ex);
        }

        return super.handleExceptionInternal(ex, problem != null ? problem : body, headers, statusCode, request);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** The base class usually passes body == null and builds the ProblemDetail later, so build it here. */
    private ProblemDetail toProblemDetail(Exception ex, Object body) {
        if (body instanceof ProblemDetail problem) {
            return problem;
        }

        if (body == null && ex instanceof ErrorResponse errorResponse) {
            return errorResponse.updateAndGetBody(getMessageSource(), LocaleContextHolder.getLocale());
        }

        return null;
    }

    private static boolean hasErrorCode(ProblemDetail problem) {
        return problem.getProperties() != null && problem.getProperties().containsKey(ERROR_CODE);
    }

    private static ProblemDetail problem(ErrorCode error) {
        return problem(toStatus(error.type()), error, error.messageTemplate());
    }

    private static ProblemDetail problem(HttpStatus status, ErrorCode error, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(status.getReasonPhrase());
        enrich(problem, error.code());

        return problem;
    }

    private static void enrich(ProblemDetail problem, String code) {
        problem.setType(URI.create(TYPE_PREFIX + code));
        problem.setProperty(ERROR_CODE, code);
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

    /** METHOD_NOT_ALLOWED -> "Request.MethodNotAllowed" */
    private static String codeFromStatus(HttpStatusCode statusCode) {
        HttpStatus status = HttpStatus.resolve(statusCode.value());

        if (status == null) {
            return "Request.Failed";
        }

        String pascalCase = Arrays.stream(status.name().split("_"))
                .map(word -> word.charAt(0) + word.substring(1).toLowerCase())
                .collect(Collectors.joining());

        return "Request." + pascalCase;
    }

    private static Map<String, List<String>> fieldErrors(MethodArgumentNotValidException ex) {
        return ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.groupingBy(
                        FieldError::getField,
                        Collectors.mapping(
                                error -> error.getDefaultMessage() == null ? "is invalid" : error.getDefaultMessage(),
                                Collectors.toList())));
    }
}
