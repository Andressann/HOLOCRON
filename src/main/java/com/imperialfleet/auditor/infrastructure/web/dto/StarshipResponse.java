package com.imperialfleet.auditor.infrastructure.web.dto;

import java.util.UUID;

public record StarshipResponse(UUID id, String name, String model, String shipClass, String status) {
}
