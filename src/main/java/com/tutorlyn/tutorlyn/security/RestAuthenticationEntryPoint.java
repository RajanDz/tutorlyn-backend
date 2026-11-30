package com.tutorlyn.tutorlyn.security;

import com.tutorlyn.tutorlyn.auth.AuthError;
import com.tutorlyn.tutorlyn.shared.errors.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Called by Spring Security when an unauthenticated request hits a protected endpoint.
 * This happens in the filter chain, before any controller, so @RestControllerAdvice would never see it.
 * Forwarding to the MVC exception resolver lets GlobalExceptionHandler produce the same ProblemDetail as everywhere else.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final HandlerExceptionResolver resolver;

    public RestAuthenticationEntryPoint(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) {
        resolver.resolveException(request, response, null, new BusinessException(AuthError.UNAUTHENTICATED));
    }
}
