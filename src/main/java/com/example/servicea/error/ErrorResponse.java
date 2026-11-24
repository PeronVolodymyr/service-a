package com.example.servicea.error;

/**
 * Wire format for API errors produced by {@link ServiceAExceptionMapper}.
 */
public record ErrorResponse(String error, String message) {
}
