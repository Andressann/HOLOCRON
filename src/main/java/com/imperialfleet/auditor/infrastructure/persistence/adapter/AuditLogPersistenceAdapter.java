package com.imperialfleet.auditor.infrastructure.persistence.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.imperialfleet.auditor.domain.event.AuditEvent;
import com.imperialfleet.auditor.domain.port.AuditLogPort;
import com.imperialfleet.auditor.infrastructure.persistence.entity.AuditLogJpaEntity;
import com.imperialfleet.auditor.infrastructure.persistence.repository.AuditLogJpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public class AuditLogPersistenceAdapter implements AuditLogPort {

    private final AuditLogJpaRepository jpaRepository;
    private final ObjectMapper objectMapper;

    public AuditLogPersistenceAdapter(AuditLogJpaRepository jpaRepository,
                                      ObjectMapper objectMapper) {
        this.jpaRepository = jpaRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void log(AuditEvent event) {
        AuditLogJpaEntity entity = new AuditLogJpaEntity();
        entity.setId(event.id());
        entity.setEventType(event.eventType());
        entity.setEntityType(event.entityType());
        entity.setEntityId(event.entityId());
        entity.setActor(event.actor());
        entity.setOccurredAt(event.occurredAt());

        try {
            String json = objectMapper.writeValueAsString(event.payload());
            entity.setPayload(json);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize audit event payload", e);
        }

        jpaRepository.save(entity);
    }
}
