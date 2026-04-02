package com.imperialfleet.auditor.infrastructure.web.dto;

import java.util.UUID;

public record PilotResponse(UUID id, String name, String rank, UUID starshipId) {
}
