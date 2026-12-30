package com.hrcommunication.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

/** The body of every error response. fieldErrors maps a form field to its problem. */
public record ApiError(LocalDateTime timestamp, int status, String message, Map<String, String> fieldErrors) {

    public static ApiError of(HttpStatus status, String message) {
        return of(status, message, Map.of());
    }

    public static ApiError of(HttpStatus status, String message, Map<String, String> fieldErrors) {
        return new ApiError(LocalDateTime.now(), status.value(), message, fieldErrors);
    }
}
