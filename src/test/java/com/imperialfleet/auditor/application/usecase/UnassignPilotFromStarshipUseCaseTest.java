package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.UnassignPilotCommand;
import com.imperialfleet.auditor.domain.event.AuditEvent;
import com.imperialfleet.auditor.domain.exception.PilotNotFoundException;
import com.imperialfleet.auditor.domain.exception.PilotNotAssignedException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.AuditLogPort;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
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
class UnassignPilotFromStarshipUseCaseTest {

    @Mock
    private PilotRepository pilotRepository;

    @Mock
    private AuditLogPort auditLogPort;

    private final UUID pilotId = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private final UUID starshipId = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final UUID auditId = UUID.fromString("00000000-0000-0000-0000-000000000099");
    private final Supplier<UUID> uuidSupplier = () -> auditId;

    private UnassignPilotFromStarshipUseCase buildUseCase() {
        return new UnassignPilotFromStarshipUseCase(pilotRepository, auditLogPort, uuidSupplier);
    }

    @Test
    void happyPath_unassignsPilotAndLogsAuditWithPreviousStarshipId() {
        var pilot = new Pilot(pilotId, "Darth Vader", PilotRank.SITH, starshipId);
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.of(pilot));
        when(pilotRepository.save(any(Pilot.class))).thenReturn(pilot);

        var command = new UnassignPilotCommand(pilotId);
        var result = buildUseCase().execute(command);

        assertThat(pilot.isAssigned()).isFalse();
        verify(pilotRepository).save(pilot);

        var eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditLogPort).log(eventCaptor.capture());
        var event = eventCaptor.getValue();
        assertThat(event.eventType()).isEqualTo("PILOT_UNASSIGNED");
        assertThat(event.entityType()).isEqualTo("PILOT");
        assertThat(event.entityId()).isEqualTo(pilotId);
        assertThat(event.actor()).isEqualTo("system");
        assertThat(event.payload()).containsEntry("previousStarshipId", starshipId.toString());

        assertThat(result).isNotNull();
    }

    @Test
    void happyPath_auditEventIdComesFromSupplier() {
        var pilot = new Pilot(pilotId, "Darth Vader", PilotRank.SITH, starshipId);
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.of(pilot));
        when(pilotRepository.save(any(Pilot.class))).thenReturn(pilot);

        var command = new UnassignPilotCommand(pilotId);
        buildUseCase().execute(command);

        var eventCaptor = ArgumentCaptor.forClass(AuditEvent.class);
        verify(auditLogPort).log(eventCaptor.capture());
        assertThat(eventCaptor.getValue().id()).isEqualTo(auditId);
    }

    @Test
    void pilotNotFound_throwsPilotNotFoundException() {
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.empty());

        var command = new UnassignPilotCommand(pilotId);

        assertThatThrownBy(() -> buildUseCase().execute(command))
                .isInstanceOf(PilotNotFoundException.class);
        verifyNoInteractions(auditLogPort);
    }

    @Test
    void pilotNotAssigned_throwsPilotNotAssignedException() {
        var unassignedPilot = Pilot.create(pilotId, "Darth Vader", PilotRank.SITH);
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.of(unassignedPilot));

        var command = new UnassignPilotCommand(pilotId);

        assertThatThrownBy(() -> buildUseCase().execute(command))
                .isInstanceOf(PilotNotAssignedException.class);
        verifyNoInteractions(auditLogPort);
    }
}
