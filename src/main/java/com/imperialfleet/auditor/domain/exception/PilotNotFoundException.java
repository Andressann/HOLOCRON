package com.imperialfleet.auditor.domain.exception;

import java.util.UUID;

public class PilotNotFoundException extends RuntimeException {

    public PilotNotFoundException(UUID id) {
        super("Pilot not found with id: " + id);
    }
}
