package com.imperialfleet.auditor.infrastructure.persistence.adapter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.imperialfleet.auditor.domain.event.AuditEvent;
import com.imperialfleet.auditor.infrastructure.persistence.entity.AuditLogJpaEntity;
import com.imperialfleet.auditor.infrastructure.persistence.repository.AuditLogJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class AuditLogPersistenceAdapterTest {

    @Autowired
    AuditLogJpaRepository jpaRepository;

    AuditLogPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new AuditLogPersistenceAdapter(jpaRepository, new ObjectMapper());
        jpaRepository.deleteAll();
    }

    @Test
    @DisplayName("log(event) creates one row in audit_log")
    void log_createsOneRow() {
        AuditEvent event = new AuditEvent(
                UUID.randomUUID(),
                "STARSHIP_REGISTERED",
                "Starship",
                UUID.randomUUID(),
                "vader@empire.gov",
                Map.of("name", "Executor"),
                Instant.now()
        );

        adapter.log(event);

        assertThat(jpaRepository.count()).isEqualTo(1L);
    }

    @Test
    @DisplayName("two log() calls produce two rows (append-only verification)")
    void log_twoCalls_twoRows() {
        UUID entityId = UUID.randomUUID();
        AuditEvent event1 = new AuditEvent(UUID.randomUUID(), "STARSHIP_REGISTERED",
                "Starship", entityId, "vader@empire.gov", Map.of(), Instant.now());
        AuditEvent event2 = new AuditEvent(UUID.randomUUID(), "STARSHIP_DECOMMISSIONED",
                "Starship", entityId, "palpatine@empire.gov", Map.of(), Instant.now());

        adapter.log(event1);
        adapter.log(event2);

        assertThat(jpaRepository.count()).isEqualTo(2L);
    }

    @Test
    @DisplayName("row content matches event fields: eventType, entityType, entityId, actor")
    void log_rowContentMatchesEventFields() {
        UUID id = UUID.randomUUID();
        UUID entityId = UUID.randomUUID();
        Instant now = Instant.now();

        AuditEvent event = new AuditEvent(
                id,
                "PILOT_ASSIGNED",
                "Pilot",
                entityId,
                "vader@empire.gov",
                Map.of("starshipId", entityId.toString()),
                now
        );

        adapter.log(event);

        List<AuditLogJpaEntity> all = jpaRepository.findAll();
        assertThat(all).hasSize(1);

        AuditLogJpaEntity saved = all.get(0);
        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getEventType()).isEqualTo("PILOT_ASSIGNED");
        assertThat(saved.getEntityType()).isEqualTo("Pilot");
        assertThat(saved.getEntityId()).isEqualTo(entityId);
        assertThat(saved.getActor()).isEqualTo("vader@empire.gov");
    }

    @Test
    @DisplayName("AuditLogPersistenceAdapter has no delete or update public methods (structural)")
    void adapter_hasNoDeleteOrUpdateMethods() {
        Method[] methods = AuditLogPersistenceAdapter.class.getMethods();

        for (Method method : methods) {
            String methodName = method.getName().toLowerCase();
            assertThat(methodName)
                    .as("Method '%s' is not allowed on append-only adapter", method.getName())
                    .doesNotContain("delete")
                    .doesNotContain("update")
                    .doesNotContain("remove");
        }
    }
}
