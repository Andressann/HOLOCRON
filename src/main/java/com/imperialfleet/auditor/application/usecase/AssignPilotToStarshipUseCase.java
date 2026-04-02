package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.AssignPilotCommand;
import com.imperialfleet.auditor.domain.event.AuditEvent;
import com.imperialfleet.auditor.domain.exception.PilotAlreadyAssignedException;
import com.imperialfleet.auditor.domain.exception.PilotNotFoundException;
import com.imperialfleet.auditor.domain.exception.StarshipNotFoundException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.AuditLogPort;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.domain.service.AssignPilotDomainService;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public class AssignPilotToStarshipUseCase {

    private final PilotRepository pilotRepository;
    private final StarshipRepository starshipRepository;
    private final AssignPilotDomainService assignPilotDomainService;
    private final AuditLogPort auditLogPort;
    private final Supplier<UUID> uuidSupplier;

    public AssignPilotToStarshipUseCase(
            PilotRepository pilotRepository,
            StarshipRepository starshipRepository,
            AssignPilotDomainService assignPilotDomainService,
            AuditLogPort auditLogPort,
            Supplier<UUID> uuidSupplier) {
        this.pilotRepository = pilotRepository;
        this.starshipRepository = starshipRepository;
        this.assignPilotDomainService = assignPilotDomainService;
        this.auditLogPort = auditLogPort;
        this.uuidSupplier = uuidSupplier;
    }

    @Transactional
    public Pilot execute(AssignPilotCommand command) {
        UUID pilotId = command.pilotId();
        UUID starshipId = command.starshipId();

        Pilot pilot = pilotRepository.findById(pilotId)
                .orElseThrow(() -> new PilotNotFoundException(pilotId));

        Starship starship = starshipRepository.findById(starshipId)
                .orElseThrow(() -> new StarshipNotFoundException(starshipId));

        if (pilot.isAssigned()) {
            throw new PilotAlreadyAssignedException(
                    "Pilot is already assigned to starship " + pilot.getStarshipId());
        }

        assignPilotDomainService.validateAssignment(starship, pilot);

        pilot.assignToStarship(starshipId);
        Pilot savedPilot = pilotRepository.save(pilot);

        AuditEvent event = new AuditEvent(
                uuidSupplier.get(),
                "PILOT_ASSIGNED",
                "PILOT",
                pilotId,
                "system",
                Map.of(
                        "starshipId", starshipId.toString(),
                        "pilotRank", pilot.getRank().name()
                ),
                Instant.now()
        );
        auditLogPort.log(event);

        return savedPilot;
    }
}
