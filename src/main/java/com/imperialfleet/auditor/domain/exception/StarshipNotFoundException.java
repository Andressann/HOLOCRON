package com.imperialfleet.auditor.domain.exception;

import java.util.UUID;

public class StarshipNotFoundException extends RuntimeException {

    public StarshipNotFoundException(UUID id) {
        super("Starship not found with id: " + id);
    }
}
