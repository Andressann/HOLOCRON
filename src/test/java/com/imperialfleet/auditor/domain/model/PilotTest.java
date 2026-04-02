package com.imperialfleet.auditor.domain.model;

import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pilot domain entity")
class PilotTest {

    private static final UUID PILOT_ID    = UUID.fromString("00000000-0000-0000-0000-000000000010");
    private static final UUID STARSHIP_ID = UUID.fromString("00000000-0000-0000-0000-000000000020");

    @Test
    @DisplayName("factory method creates pilot unassigned (starshipId == null)")
    void create_shouldInitializeUnassigned() {
        Pilot pilot = Pilot.create(PILOT_ID, "Darth Vader", PilotRank.SITH);

        assertEquals(PILOT_ID, pilot.getId());
        assertEquals("Darth Vader", pilot.getName());
        assertEquals(PilotRank.SITH, pilot.getRank());
        assertNull(pilot.getStarshipId());
        assertFalse(pilot.isAssigned());
    }

    @Test
    @DisplayName("assignToStarship sets starshipId and isAssigned returns true")
    void assignToStarship_shouldSetStarshipIdAndMarkAssigned() {
        Pilot pilot = Pilot.create(PILOT_ID, "Darth Vader", PilotRank.SITH);

        pilot.assignToStarship(STARSHIP_ID);

        assertEquals(STARSHIP_ID, pilot.getStarshipId());
        assertTrue(pilot.isAssigned());
    }

    @Test
    @DisplayName("unassignFromStarship clears starshipId and isAssigned returns false")
    void unassignFromStarship_shouldClearStarshipId() {
        Pilot pilot = Pilot.create(PILOT_ID, "Darth Vader", PilotRank.SITH);
        pilot.assignToStarship(STARSHIP_ID);

        pilot.unassignFromStarship();

        assertNull(pilot.getStarshipId());
        assertFalse(pilot.isAssigned());
    }

    @Test
    @DisplayName("reassigning to a different starship replaces the previous assignment")
    void assignToStarship_replacesExistingAssignment() {
        UUID otherShipId = UUID.fromString("00000000-0000-0000-0000-000000000030");
        Pilot pilot = Pilot.create(PILOT_ID, "Darth Vader", PilotRank.SITH);
        pilot.assignToStarship(STARSHIP_ID);

        pilot.assignToStarship(otherShipId);

        assertEquals(otherShipId, pilot.getStarshipId());
        assertTrue(pilot.isAssigned());
    }

    @Test
    @DisplayName("reconstitution constructor sets all fields including existing starshipId")
    void reconstitutionConstructor_shouldSetAllFields() {
        Pilot pilot = new Pilot(PILOT_ID, "Wedge Antilles", PilotRank.OFFICER, STARSHIP_ID);

        assertEquals(PILOT_ID, pilot.getId());
        assertEquals("Wedge Antilles", pilot.getName());
        assertEquals(PilotRank.OFFICER, pilot.getRank());
        assertEquals(STARSHIP_ID, pilot.getStarshipId());
        assertTrue(pilot.isAssigned());
    }

    @Test
    @DisplayName("reconstitution with null starshipId means unassigned")
    void reconstitutionConstructor_withNullStarshipId_isUnassigned() {
        Pilot pilot = new Pilot(PILOT_ID, "Luke Skywalker", PilotRank.CADET, null);

        assertNull(pilot.getStarshipId());
        assertFalse(pilot.isAssigned());
    }

    @Test
    @DisplayName("getters return correct rank for all PilotRank values")
    void rankGetters_allValues() {
        Pilot sith    = Pilot.create(UUID.randomUUID(), "Vader",   PilotRank.SITH);
        Pilot officer = Pilot.create(UUID.randomUUID(), "Piett",   PilotRank.OFFICER);
        Pilot cadet   = Pilot.create(UUID.randomUUID(), "Ezra",    PilotRank.CADET);

        assertEquals(PilotRank.SITH,    sith.getRank());
        assertEquals(PilotRank.OFFICER, officer.getRank());
        assertEquals(PilotRank.CADET,   cadet.getRank());
    }
}
