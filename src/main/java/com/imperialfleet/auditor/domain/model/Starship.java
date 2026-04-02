package com.imperialfleet.auditor.domain.model;

import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;

import java.util.UUID;

/**
 * Starship domain entity — pure Java, no framework dependencies.
 * <p>
 * Invariants enforced here: none beyond structural validity.
 * Business rules (e.g. "cannot reactivate a decommissioned ship") live
 * in use cases, not in this entity.
 */
public class Starship {

    private final UUID id;
    private final String name;
    private final String model;
    private final ShipClass shipClass;
    private StarshipStatus status;

    /**
     * Factory method — creates a brand-new Starship with ACTIVE status.
     */
    public static Starship create(UUID id, String name, String model, ShipClass shipClass) {
        return new Starship(id, name, model, shipClass, StarshipStatus.ACTIVE);
    }

    /**
     * Full constructor for reconstitution from persistence.
     */
    public Starship(UUID id, String name, String model, ShipClass shipClass, StarshipStatus status) {
        this.id = id;
        this.name = name;
        this.model = model;
        this.shipClass = shipClass;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getModel() {
        return model;
    }

    public ShipClass getShipClass() {
        return shipClass;
    }

    public StarshipStatus getStatus() {
        return status;
    }

    public void updateStatus(StarshipStatus newStatus) {
        this.status = newStatus;
    }
}
