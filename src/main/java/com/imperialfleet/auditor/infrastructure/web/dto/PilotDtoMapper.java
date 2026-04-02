package com.imperialfleet.auditor.infrastructure.web.dto;

import com.imperialfleet.auditor.domain.model.Pilot;

/**
 * Static mapper between {@link Pilot} domain model and web DTOs.
 */
public final class PilotDtoMapper {

    private PilotDtoMapper() {
        // utility class — no instances
    }

    public static PilotResponse toResponse(Pilot pilot) {
        return new PilotResponse(
                pilot.getId(),
                pilot.getName(),
                pilot.getRank().name(),
                pilot.getStarshipId()
        );
    }
}
