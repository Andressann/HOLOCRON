package com.imperialfleet.auditor.application.command;

import java.util.UUID;

public record UpdateStarshipStatusCommand(UUID starshipId, String newStatus) {
}
