package com.imperialfleet.auditor.domain.model;

import com.imperialfleet.auditor.domain.valueobject.PilotRank;

import java.util.UUID;

/**
 * Pilot domain entity — pure Java, no framework dependencies.
 * <p>
 * A Pilot is unassigned when {@code starshipId} is {@code null}.
 * Assignment/unassignment business rules (e.g. rank restrictions,
 * already-assigned checks) are enforced by use cases, not this entity.
 */
public class Pilot {

    private final UUID id;
    private final String name;
    private final PilotRank rank;
    private UUID starshipId;

    /**
     * Factory method — creates a new Pilot with no starship assignment.
     */
    public static Pilot create(UUID id, String name, PilotRank rank) {
        return new Pilot(id, name, rank, null);
    }

    /**
     * Full constructor for reconstitution from persistence.
     */
    public Pilot(UUID id, String name, PilotRank rank, UUID starshipId) {
        this.id = id;
        this.name = name;
        this.rank = rank;
        this.starshipId = starshipId;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public PilotRank getRank() {
        return rank;
    }

    public UUID getStarshipId() {
        return starshipId;
    }

    public boolean isAssigned() {
        return starshipId != null;
    }

    public void assignToStarship(UUID starshipId) {
        this.starshipId = starshipId;
    }

    public void unassignFromStarship() {
        this.starshipId = null;
    }
}
