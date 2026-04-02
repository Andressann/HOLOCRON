package com.imperialfleet.auditor.domain.exception;

/**
 * Thrown when attempting to unassign a pilot that is not currently assigned to any starship.
 * Maps to HTTP 409 Conflict.
 */
public class PilotNotAssignedException extends RuntimeException {

    public PilotNotAssignedException(String message) {
        super(message);
    }
}
