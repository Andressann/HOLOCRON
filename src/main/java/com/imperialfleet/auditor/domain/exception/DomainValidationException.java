package com.imperialfleet.auditor.domain.exception;

/**
 * Thrown when domain input fails basic validation (null fields, blank strings, etc.).
 * Maps to HTTP 400 Bad Request.
 */
public class DomainValidationException extends RuntimeException {

    public DomainValidationException(String message) {
        super(message);
    }
}
