package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.CreatePilotCommand;
import com.imperialfleet.auditor.domain.exception.DomainValidationException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreatePilotUseCaseTest {

    @Mock
    private PilotRepository pilotRepository;

    private final UUID fixedUuid = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private final Supplier<UUID> uuidSupplier = () -> fixedUuid;

    @Test
    void happyPath_createsSithPilotUnassigned() {
        var command = new CreatePilotCommand("Darth Vader", "SITH");
        var expectedPilot = Pilot.create(fixedUuid, "Darth Vader", PilotRank.SITH);
        when(pilotRepository.save(any(Pilot.class))).thenReturn(expectedPilot);

        var useCase = new CreatePilotUseCase(pilotRepository, uuidSupplier);
        var result = useCase.execute(command);

        assertThat(result.getId()).isEqualTo(fixedUuid);
        assertThat(result.getName()).isEqualTo("Darth Vader");
        assertThat(result.getRank()).isEqualTo(PilotRank.SITH);
        assertThat(result.isAssigned()).isFalse();
        assertThat(result.getStarshipId()).isNull();
    }

    @Test
    void happyPath_createsOfficerPilot() {
        var command = new CreatePilotCommand("Moff Tarkin", "OFFICER");
        var expectedPilot = Pilot.create(fixedUuid, "Moff Tarkin", PilotRank.OFFICER);
        when(pilotRepository.save(any(Pilot.class))).thenReturn(expectedPilot);

        var useCase = new CreatePilotUseCase(pilotRepository, uuidSupplier);
        var result = useCase.execute(command);

        assertThat(result.getRank()).isEqualTo(PilotRank.OFFICER);
        assertThat(result.isAssigned()).isFalse();
    }

    @Test
    void happyPath_createsCadetPilot() {
        var command = new CreatePilotCommand("Stormtrooper-001", "CADET");
        var expectedPilot = Pilot.create(fixedUuid, "Stormtrooper-001", PilotRank.CADET);
        when(pilotRepository.save(any(Pilot.class))).thenReturn(expectedPilot);

        var useCase = new CreatePilotUseCase(pilotRepository, uuidSupplier);
        var result = useCase.execute(command);

        assertThat(result.getRank()).isEqualTo(PilotRank.CADET);
    }

    @Test
    void invalidRank_throwsDomainValidationException() {
        var command = new CreatePilotCommand("Darth Vader", "JEDI");

        var useCase = new CreatePilotUseCase(pilotRepository, uuidSupplier);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(DomainValidationException.class);
    }

    @Test
    void nullRank_throwsDomainValidationException() {
        var command = new CreatePilotCommand("Darth Vader", null);

        var useCase = new CreatePilotUseCase(pilotRepository, uuidSupplier);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(DomainValidationException.class);
    }
}
