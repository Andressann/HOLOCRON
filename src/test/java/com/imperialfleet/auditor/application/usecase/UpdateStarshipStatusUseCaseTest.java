package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.UpdateStarshipStatusCommand;
import com.imperialfleet.auditor.domain.exception.DomainValidationException;
import com.imperialfleet.auditor.domain.exception.StarshipNotFoundException;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateStarshipStatusUseCaseTest {

    @Mock
    private StarshipRepository starshipRepository;

    private final UUID starshipId = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test
    void happyPath_updatesAndSavesStarship() {
        var starship = new Starship(starshipId, "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.of(starship));
        when(starshipRepository.save(any(Starship.class))).thenReturn(starship);

        var command = new UpdateStarshipStatusCommand(starshipId, "INACTIVE");
        var useCase = new UpdateStarshipStatusUseCase(starshipRepository);
        var result = useCase.execute(command);

        verify(starshipRepository).save(starship);
        assertThat(result.getStatus()).isEqualTo(StarshipStatus.INACTIVE);
    }

    @Test
    void happyPath_activeToDecommissioned() {
        var starship = new Starship(starshipId, "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.of(starship));
        when(starshipRepository.save(any(Starship.class))).thenReturn(starship);

        var command = new UpdateStarshipStatusCommand(starshipId, "DECOMMISSIONED");
        var useCase = new UpdateStarshipStatusUseCase(starshipRepository);
        var result = useCase.execute(command);

        assertThat(result.getStatus()).isEqualTo(StarshipStatus.DECOMMISSIONED);
    }

    @Test
    void starshipNotFound_throwsStarshipNotFoundException() {
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.empty());

        var command = new UpdateStarshipStatusCommand(starshipId, "INACTIVE");
        var useCase = new UpdateStarshipStatusUseCase(starshipRepository);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(StarshipNotFoundException.class);
    }

    @Test
    void decommissionedToActive_throwsDomainValidationException() {
        var starship = new Starship(starshipId, "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.DECOMMISSIONED);
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.of(starship));

        var command = new UpdateStarshipStatusCommand(starshipId, "ACTIVE");
        var useCase = new UpdateStarshipStatusUseCase(starshipRepository);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(DomainValidationException.class)
                .hasMessageContaining("decommissioned");
    }

    @Test
    void invalidStatus_throwsDomainValidationException() {
        var starship = new Starship(starshipId, "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.of(starship));

        var command = new UpdateStarshipStatusCommand(starshipId, "UNKNOWN_STATUS");
        var useCase = new UpdateStarshipStatusUseCase(starshipRepository);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(DomainValidationException.class);
    }
}
