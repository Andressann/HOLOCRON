package com.imperialfleet.auditor.domain.exception;

/**
 * Thrown when attempting to assign a pilot that is already assigned to a starship.
 * Maps to HTTP 409 Conflict.
 */
public class PilotAlreadyAssignedException extends RuntimeException {

    public PilotAlreadyAssignedException(String message) {
        super(message);
    }
}
