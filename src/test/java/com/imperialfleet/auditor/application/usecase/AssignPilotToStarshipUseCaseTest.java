package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.AssignPilotCommand;
import com.imperialfleet.auditor.domain.event.AuditEvent;
import com.imperialfleet.auditor.domain.exception.PilotAlreadyAssignedException;
import com.imperialfleet.auditor.domain.exception.PilotNotFoundException;
import com.imperialfleet.auditor.domain.exception.RankRestrictionException;
import com.imperialfleet.auditor.domain.exception.StarshipNotFoundException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.AuditLogPort;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.domain.service.AssignPilotDomainService;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignPilotToStarshipUseCaseTest {

    @Mock
    private PilotRepository pilotRepository;

    @Mock
    private StarshipRepository starshipRepository;

    @Mock
    private AssignPilotDomainService assignPilotDomainService;

    @Mock
    private AuditLogPort auditLogPort;

    private final UUID pilotId = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private final UUID starshipId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID auditId = UUID.fromString("00000000-0000-0000-0000-000000000099");
    private final Supplier<UUID> uuidSupplier = () -> auditId;

    private AssignPilotToStarshipUseCase buildUseCase() {
        return new AssignPilotToStarshipUseCase(
                pilotRepository, starshipRepository, assignPilotDomainService, auditLogPort, uuidSupplier);
    }

    @Test
    void happyPath_fetchesBothValidatesAssignsSavesAndLogs() {
        var pilot = Pilot.create(pilotId, "Darth Vader", PilotRank.SITH);
        var starship = new Starship(starshipId, "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.of(pilot));
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.of(starship));
        when(pilotRepository.save(any(Pilot.class))).thenReturn(pilot);

        var command = new AssignPilotCommand(pilotId, starshipId);
        var result = buildUseCase().execute(command);

        verify(assignPilotDomainService).validateAssignment(starship, pilot);
        assertThat(pilot.getStarshipId()).isEqualTo(starshipId);
        verify(pilotRepository).save(pilot);

        var eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditLogPort).log(eventCaptor.capture());
        var event = eventCaptor.getValue();
        assertThat(event.eventType()).isEqualTo("PILOT_ASSIGNED");
        assertThat(event.entityType()).isEqualTo("PILOT");
        assertThat(event.entityId()).isEqualTo(pilotId);
        assertThat(event.actor()).isEqualTo("system");
        assertThat(event.payload()).containsEntry("starshipId", starshipId.toString());
        assertThat(event.payload()).containsEntry("pilotRank", "SITH");

        assertThat(result).isNotNull();
    }

    @Test
    void pilotNotFound_throwsPilotNotFoundException() {
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.empty());

        var command = new AssignPilotCommand(pilotId, starshipId);

        assertThatThrownBy(() -> buildUseCase().execute(command))
                .isInstanceOf(PilotNotFoundException.class);
        verifyNoInteractions(starshipRepository, assignPilotDomainService, auditLogPort);
    }

    @Test
    void starshipNotFound_throwsStarshipNotFoundException() {
        var pilot = Pilot.create(pilotId, "Darth Vader", PilotRank.SITH);
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.of(pilot));
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.empty());

        var command = new AssignPilotCommand(pilotId, starshipId);

        assertThatThrownBy(() -> buildUseCase().execute(command))
                .isInstanceOf(StarshipNotFoundException.class);
        verifyNoInteractions(assignPilotDomainService, auditLogPort);
    }

    @Test
    void br01Violation_rankRestrictionExceptionPropagates() {
        var cadet = Pilot.create(pilotId, "Cadet Rex", PilotRank.CADET);
        var destroyer = new Starship(starshipId, "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.of(cadet));
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.of(destroyer));
        doThrow(new RankRestrictionException("CADET rank is insufficient"))
                .when(assignPilotDomainService).validateAssignment(destroyer, cadet);

        var command = new AssignPilotCommand(pilotId, starshipId);

        assertThatThrownBy(() -> buildUseCase().execute(command))
                .isInstanceOf(RankRestrictionException.class);
        verifyNoInteractions(auditLogPort);
    }

    @Test
    void pilotAlreadyAssigned_throwsPilotAlreadyAssignedException() {
        var pilot = new Pilot(pilotId, "Darth Vader", PilotRank.SITH, starshipId);
        var starship = new Starship(starshipId, "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.of(pilot));
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.of(starship));

        var command = new AssignPilotCommand(pilotId, starshipId);

        assertThatThrownBy(() -> buildUseCase().execute(command))
                .isInstanceOf(PilotAlreadyAssignedException.class);
        verifyNoInteractions(assignPilotDomainService, auditLogPort);
    }
}
