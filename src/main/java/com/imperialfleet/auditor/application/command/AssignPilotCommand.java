package com.imperialfleet.auditor.application.command;

import java.util.UUID;

public record AssignPilotCommand(UUID pilotId, UUID starshipId) {
}
