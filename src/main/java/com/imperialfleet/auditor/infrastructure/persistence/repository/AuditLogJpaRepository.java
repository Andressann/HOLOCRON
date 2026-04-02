package com.imperialfleet.auditor.infrastructure.persistence.repository;

import com.imperialfleet.auditor.infrastructure.persistence.entity.AuditLogJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data repository for audit_log.
 * <p>
 * APPEND-ONLY — no custom queries, no delete operations.
 * Only {@code save} and read methods are available via JpaRepository.
 */
public interface AuditLogJpaRepository extends JpaRepository<AuditLogJpaEntity, UUID> {
}
