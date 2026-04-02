package com.imperialfleet.auditor.domain.valueobject;

public enum ShipClass {
    DESTROYER,
    CRUISER,
    FIGHTER;

    public boolean requiresMinimumOfficerRank() {
        return this == DESTROYER;
    }
}
