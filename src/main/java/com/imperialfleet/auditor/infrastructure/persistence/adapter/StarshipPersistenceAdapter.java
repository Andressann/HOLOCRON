package com.imperialfleet.auditor.infrastructure.persistence.adapter;

import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.infrastructure.persistence.mapper.StarshipMapper;
import com.imperialfleet.auditor.infrastructure.persistence.repository.StarshipJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class StarshipPersistenceAdapter implements StarshipRepository {

    private final StarshipJpaRepository jpaRepository;

    public StarshipPersistenceAdapter(StarshipJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Starship save(Starship starship) {
        var entity = jpaRepository.findById(starship.getId())
                .orElseGet(() -> StarshipMapper.toJpaEntity(starship));
        entity.setName(starship.getName());
        entity.setModel(starship.getModel());
        entity.setShipClass(starship.getShipClass().name());
        entity.setStatus(starship.getStatus().name());
        return StarshipMapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Starship> findById(UUID id) {
        return jpaRepository.findById(id).map(StarshipMapper::toDomain);
    }

    @Override
    public List<Starship> findAll() {
        return jpaRepository.findAll().stream()
                .map(StarshipMapper::toDomain)
                .toList();
    }
}
