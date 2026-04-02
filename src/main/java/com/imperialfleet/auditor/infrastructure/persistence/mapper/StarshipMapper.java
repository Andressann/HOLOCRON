package com.imperialfleet.auditor.infrastructure.persistence.mapper;

import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
import com.imperialfleet.auditor.infrastructure.persistence.entity.StarshipJpaEntity;

/**
 * Static mapper between {@link StarshipJpaEntity} and {@link Starship} domain model.
 * <p>
 * Uses String fields in JPA entity and converts to/from enums at this boundary.
 */
public final class StarshipMapper {

    private StarshipMapper() {
        // utility class — no instances
    }

    public static Starship toDomain(StarshipJpaEntity entity) {
        return new Starship(
                entity.getId(),
                entity.getName(),
                entity.getModel(),
                ShipClass.valueOf(entity.getShipClass()),
                StarshipStatus.valueOf(entity.getStatus())
        );
    }

    public static StarshipJpaEntity toJpaEntity(Starship starship) {
        StarshipJpaEntity entity = new StarshipJpaEntity();
        entity.setId(starship.getId());
        entity.setName(starship.getName());
        entity.setModel(starship.getModel());
        entity.setShipClass(starship.getShipClass().name());
        entity.setStatus(starship.getStatus().name());
        return entity;
    }
}
