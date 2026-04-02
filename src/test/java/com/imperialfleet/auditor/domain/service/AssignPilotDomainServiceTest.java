package com.imperialfleet.auditor.domain.service;

import com.imperialfleet.auditor.domain.exception.RankRestrictionException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BR-01: A CADET pilot cannot operate a DESTROYER.
 * All other rank/ship combinations are allowed.
 */
@DisplayName("AssignPilotDomainService — rank restriction business rule (BR-01)")
class AssignPilotDomainServiceTest {

    private AssignPilotDomainService service;

    private Starship destroyer;
    private Starship cruiser;
    private Starship fighter;

    private Pilot cadet;
    private Pilot officer;
    private Pilot sith;

    @BeforeEach
    void setUp() {
        service = new AssignPilotDomainService();

        destroyer = Starship.create(UUID.randomUUID(), "Executor",  "Imperial I-class", ShipClass.DESTROYER);
        cruiser   = Starship.create(UUID.randomUUID(), "Devastator", "Imperial II-class", ShipClass.CRUISER);
        fighter   = Starship.create(UUID.randomUUID(), "Ghost",      "VCX-100",           ShipClass.FIGHTER);

        cadet   = Pilot.create(UUID.randomUUID(), "Ezra Bridger",  PilotRank.CADET);
        officer = Pilot.create(UUID.randomUUID(), "Admiral Piett", PilotRank.OFFICER);
        sith    = Pilot.create(UUID.randomUUID(), "Darth Vader",   PilotRank.SITH);
    }

    // ── Forbidden combinations ────────────────────────────────────────────────

    @Test
    @DisplayName("BR-01: CADET + DESTROYER → throws RankRestrictionException")
    void cadetOnDestroyer_shouldThrowRankRestrictionException() {
        assertThrows(
                RankRestrictionException.class,
                () -> service.validateAssignment(destroyer, cadet)
        );
    }

    // ── Allowed combinations ──────────────────────────────────────────────────

    @Test
    @DisplayName("SITH + DESTROYER → no exception")
    void sithOnDestroyer_shouldNotThrow() {
        assertDoesNotThrow(() -> service.validateAssignment(destroyer, sith));
    }

    @Test
    @DisplayName("OFFICER + DESTROYER → no exception")
    void officerOnDestroyer_shouldNotThrow() {
        assertDoesNotThrow(() -> service.validateAssignment(destroyer, officer));
    }

    @Test
    @DisplayName("CADET + CRUISER → no exception")
    void cadetOnCruiser_shouldNotThrow() {
        assertDoesNotThrow(() -> service.validateAssignment(cruiser, cadet));
    }

    @Test
    @DisplayName("CADET + FIGHTER → no exception")
    void cadetOnFighter_shouldNotThrow() {
        assertDoesNotThrow(() -> service.validateAssignment(fighter, cadet));
    }

    @Test
    @DisplayName("SITH + CRUISER → no exception")
    void sithOnCruiser_shouldNotThrow() {
        assertDoesNotThrow(() -> service.validateAssignment(cruiser, sith));
    }

    // ── Exception message quality ─────────────────────────────────────────────

    @Test
    @DisplayName("RankRestrictionException message mentions CADET and DESTROYER")
    void cadetOnDestroyer_exceptionMessageIsDescriptive() {
        RankRestrictionException ex = assertThrows(
                RankRestrictionException.class,
                () -> service.validateAssignment(destroyer, cadet)
        );
        String msg = ex.getMessage().toUpperCase();
        assertTrue(msg.contains("CADET") || msg.contains("DESTROYER"),
                "Expected exception message to reference CADET or DESTROYER, got: " + ex.getMessage());
    }
}
