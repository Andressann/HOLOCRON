package com.imperialfleet.auditor.domain.valueobject;

public enum PilotRank {
    SITH(3),
    OFFICER(2),
    CADET(1);

    private final int clearanceLevel;

    PilotRank(int clearanceLevel) {
        this.clearanceLevel = clearanceLevel;
    }

    public int getClearanceLevel() {
        return clearanceLevel;
    }

    public boolean canOperateDestroyer() {
        return this == SITH || this == OFFICER;
    }
}
