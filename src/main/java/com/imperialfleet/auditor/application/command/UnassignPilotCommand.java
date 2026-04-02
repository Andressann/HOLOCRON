package com.imperialfleet.auditor.application.command;

import java.util.UUID;

public record UnassignPilotCommand(UUID pilotId) {
}
