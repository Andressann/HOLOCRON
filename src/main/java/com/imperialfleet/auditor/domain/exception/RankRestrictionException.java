package com.imperialfleet.auditor.domain.exception;

/**
 * Thrown when a pilot's rank is insufficient to operate a given ship class.
 * Maps to HTTP 422 Unprocessable Entity.
 * <p>
 * Extends {@link InvalidPilotAssignmentException} so the exception hierarchy
 * allows a single handler to catch all assignment violations if needed.
 */
public class RankRestrictionException extends InvalidPilotAssignmentException {

    public RankRestrictionException(String message) {
        super(message);
    }
}
