package com.imperialfleet.auditor.domain.service;

import com.imperialfleet.auditor.domain.exception.RankRestrictionException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;

/**
 * Domain service that enforces pilot assignment business rules.
 * <p>
 * BR-01: A CADET pilot cannot be assigned to a DESTROYER-class starship.
 * <p>
 * Pure Java — no Spring or any framework import.
 */
public class AssignPilotDomainService {

    /**
     * Validates whether the given pilot is allowed to operate the given starship.
     *
     * @param starship the target starship
     * @param pilot    the pilot to assign
     * @throws RankRestrictionException if BR-01 is violated (CADET → DESTROYER)
     */
    public void validateAssignment(Starship starship, Pilot pilot) {
        if (starship.getShipClass() == ShipClass.DESTROYER
                && pilot.getRank() == PilotRank.CADET) {
            throw new RankRestrictionException(
                    "CADET rank is insufficient to operate a DESTROYER-class starship. " +
                    "Minimum required rank: OFFICER."
            );
        }
    }
}
