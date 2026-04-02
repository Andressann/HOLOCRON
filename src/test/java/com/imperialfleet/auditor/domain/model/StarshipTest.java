package com.imperialfleet.auditor.domain.model;

import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Starship domain entity")
class StarshipTest {

    private static final UUID FIXED_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test
    @DisplayName("factory method creates starship with ACTIVE status")
    void create_shouldInitializeWithActiveStatus() {
        Starship starship = Starship.create(FIXED_ID, "Executor", "Imperial I-class", ShipClass.DESTROYER);

        assertEquals(FIXED_ID, starship.getId());
        assertEquals("Executor", starship.getName());
        assertEquals("Imperial I-class", starship.getModel());
        assertEquals(ShipClass.DESTROYER, starship.getShipClass());
        assertEquals(StarshipStatus.ACTIVE, starship.getStatus());
    }

    @Test
    @DisplayName("factory method id, name, model and shipClass are final — getters return constructed values")
    void create_gettersReturnCorrectValues() {
        Starship starship = Starship.create(FIXED_ID, "Devastator", "Imperial II-class", ShipClass.CRUISER);

        assertEquals(FIXED_ID, starship.getId());
        assertEquals("Devastator", starship.getName());
        assertEquals("Imperial II-class", starship.getModel());
        assertEquals(ShipClass.CRUISER, starship.getShipClass());
    }

    @Test
    @DisplayName("updateStatus changes status field")
    void updateStatus_shouldMutateStatus() {
        Starship starship = Starship.create(FIXED_ID, "Executor", "Imperial I-class", ShipClass.DESTROYER);

        starship.updateStatus(StarshipStatus.INACTIVE);

        assertEquals(StarshipStatus.INACTIVE, starship.getStatus());
    }

    @Test
    @DisplayName("updateStatus to DECOMMISSIONED then back to ACTIVE — entity allows it (business rule enforced in use case)")
    void updateStatus_decommissionedThenActive_entityAllowsMutation() {
        Starship starship = Starship.create(FIXED_ID, "Executor", "Imperial I-class", ShipClass.DESTROYER);

        starship.updateStatus(StarshipStatus.DECOMMISSIONED);
        assertEquals(StarshipStatus.DECOMMISSIONED, starship.getStatus());

        // The ENTITY itself does NOT enforce the no-reactivation rule —
        // that's a use-case concern. The entity simply stores what it's given.
        starship.updateStatus(StarshipStatus.ACTIVE);
        assertEquals(StarshipStatus.ACTIVE, starship.getStatus());
    }

    @Test
    @DisplayName("reconstitution constructor sets all fields including arbitrary status")
    void reconstitutionConstructor_shouldSetAllFields() {
        Starship starship = new Starship(FIXED_ID, "Ghost", "VCX-100", ShipClass.FIGHTER, StarshipStatus.INACTIVE);

        assertEquals(FIXED_ID, starship.getId());
        assertEquals("Ghost", starship.getName());
        assertEquals("VCX-100", starship.getModel());
        assertEquals(ShipClass.FIGHTER, starship.getShipClass());
        assertEquals(StarshipStatus.INACTIVE, starship.getStatus());
    }
}
