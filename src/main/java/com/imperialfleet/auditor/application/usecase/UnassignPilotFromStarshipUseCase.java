package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.UnassignPilotCommand;
import com.imperialfleet.auditor.domain.event.AuditEvent;
import com.imperialfleet.auditor.domain.exception.PilotNotFoundException;
import com.imperialfleet.auditor.domain.exception.PilotNotAssignedException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.AuditLogPort;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class UnassignPilotFromStarshipUseCase {

    private final PilotRepository pilotRepository;
    private final AuditLogPort auditLogPort;
    private final Supplier<UUID> uuidSupplier;

    public UnassignPilotFromStarshipUseCase(
            PilotRepository pilotRepository,
            AuditLogPort auditLogPort,
            Supplier<UUID> uuidSupplier) {
        this.pilotRepository = pilotRepository;
        this.auditLogPort = auditLogPort;
        this.uuidSupplier = uuidSupplier;
    }

    @Transactional
    public Pilot execute(UnassignPilotCommand command) {
        UUID pilotId = command.pilotId();

        Pilot pilot = pilotRepository.findById(pilotId)
                .orElseThrow(() -> new PilotNotFoundException(pilotId));

        if (!pilot.isAssigned()) {
            throw new PilotNotAssignedException("Pilot is not assigned to any starship");
        }

        UUID previousStarshipId = pilot.getStarshipId();

        pilot.unassignFromStarship();
        Pilot savedPilot = pilotRepository.save(pilot);

        AuditEvent event = new AuditEvent(
                uuidSupplier.get(),
                "PILOT_UNASSIGNED",
                "PILOT",
                pilotId,
                "system",
                Map.of("previousStarshipId", previousStarshipId.toString()),
                Instant.now()
        );
        auditLogPort.log(event);

        return savedPilot;
    }
}
