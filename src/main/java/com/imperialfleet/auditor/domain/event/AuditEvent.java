package com.imperialfleet.auditor.domain.event;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Immutable domain event representing a significant action performed on
 * an entity within the Imperial Fleet system.
 * <p>
 * Java record — compiler generates constructor, accessors, equals, hashCode, toString.
 * No framework dependencies.
 */
public record AuditEvent(
        UUID id,
        String eventType,
        String entityType,
        UUID entityId,
        String actor,
        Map<String, Object> payload,
        Instant occurredAt
) {
}
