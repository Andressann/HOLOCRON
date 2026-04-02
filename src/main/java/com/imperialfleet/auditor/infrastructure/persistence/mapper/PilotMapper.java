package com.imperialfleet.auditor.infrastructure.persistence.mapper;

import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import com.imperialfleet.auditor.infrastructure.persistence.entity.PilotJpaEntity;

/**
 * Static mapper between {@link PilotJpaEntity} and {@link Pilot} domain model.
 * <p>
 * Uses String fields in JPA entity and converts to/from enums at this boundary.
 * {@code starshipId} may be {@code null} for unassigned pilots.
 */
public final class PilotMapper {

    private PilotMapper() {
        // utility class — no instances
    }

    public static Pilot toDomain(PilotJpaEntity entity) {
        return new Pilot(
                entity.getId(),
                entity.getName(),
                PilotRank.valueOf(entity.getRank()),
                entity.getStarshipId()   // nullable — null means unassigned
        );
    }

    public static PilotJpaEntity toJpaEntity(Pilot pilot) {
        PilotJpaEntity entity = new PilotJpaEntity();
        entity.setId(pilot.getId());
        entity.setName(pilot.getName());
        entity.setRank(pilot.getRank().name());
        entity.setStarshipId(pilot.getStarshipId());  // nullable
        return entity;
    }
}
