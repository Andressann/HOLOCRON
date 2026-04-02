package com.imperialfleet.auditor.infrastructure.web.dto;

import com.imperialfleet.auditor.domain.model.Starship;

/**
 * Static mapper between {@link Starship} domain model and web DTOs.
 */
public final class StarshipDtoMapper {

    private StarshipDtoMapper() {
        // utility class — no instances
    }

    public static StarshipResponse toResponse(Starship starship) {
        return new StarshipResponse(
                starship.getId(),
                starship.getName(),
                starship.getModel(),
                starship.getShipClass().name(),
                starship.getStatus().name()
        );
    }
}
