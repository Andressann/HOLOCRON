package com.imperialfleet.auditor.domain.exception;

/**
 * Thrown when an operation is attempted on a starship that is not in ACTIVE status.
 * Maps to HTTP 422 Unprocessable Entity.
 */
public class StarshipNotOperationalException extends RuntimeException {

    public StarshipNotOperationalException(String message) {
        super(message);
    }
}
