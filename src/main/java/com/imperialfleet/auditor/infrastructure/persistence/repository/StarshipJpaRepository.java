package com.imperialfleet.auditor.infrastructure.persistence.repository;

import com.imperialfleet.auditor.infrastructure.persistence.entity.StarshipJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StarshipJpaRepository extends JpaRepository<StarshipJpaEntity, UUID> {
}
