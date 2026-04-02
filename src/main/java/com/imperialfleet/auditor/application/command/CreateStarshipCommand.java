package com.imperialfleet.auditor.application.command;

public record CreateStarshipCommand(String name, String model, String shipClass) {
}
