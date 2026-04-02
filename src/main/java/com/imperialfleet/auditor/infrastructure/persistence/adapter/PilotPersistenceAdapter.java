package com.imperialfleet.auditor.infrastructure.persistence.adapter;

import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.infrastructure.persistence.mapper.PilotMapper;
import com.imperialfleet.auditor.infrastructure.persistence.repository.PilotJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PilotPersistenceAdapter implements PilotRepository {

    private final PilotJpaRepository jpaRepository;

    public PilotPersistenceAdapter(PilotJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Pilot save(Pilot pilot) {
        var entity = jpaRepository.findById(pilot.getId())
                .orElseGet(() -> PilotMapper.toJpaEntity(pilot));
        entity.setName(pilot.getName());
        entity.setRank(pilot.getRank().name());
        entity.setStarshipId(pilot.getStarshipId());
        return PilotMapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Pilot> findById(UUID id) {
        return jpaRepository.findById(id).map(PilotMapper::toDomain);
    }

    @Override
    public List<Pilot> findAll() {
        return jpaRepository.findAll().stream()
                .map(PilotMapper::toDomain)
                .toList();
    }
}
