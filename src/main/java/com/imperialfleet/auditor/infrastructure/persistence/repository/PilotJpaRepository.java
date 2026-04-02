package com.imperialfleet.auditor.infrastructure.persistence.repository;

import com.imperialfleet.auditor.infrastructure.persistence.entity.PilotJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PilotJpaRepository extends JpaRepository<PilotJpaEntity, UUID> {
}
