package com.gt.consentledger.web;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse denied(AccessDeniedException e) {
        return new ErrorResponse("FORBIDDEN", e.getMessage());
    }

    public record ErrorResponse(String code, String message) {}
}