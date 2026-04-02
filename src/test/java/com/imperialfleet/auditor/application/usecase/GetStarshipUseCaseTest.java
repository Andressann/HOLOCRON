package com.imperialfleet.auditor.application.usecase;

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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetStarshipUseCaseTest {

    @Mock
    private StarshipRepository starshipRepository;

    private final UUID starshipId = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Test
    void found_returnsStarship() {
        var starship = new Starship(starshipId, "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.of(starship));

        var useCase = new GetStarshipUseCase(starshipRepository);
        var result = useCase.execute(starshipId);

        assertThat(result.getId()).isEqualTo(starshipId);
        assertThat(result.getName()).isEqualTo("Executor");
    }

    @Test
    void notFound_throwsStarshipNotFoundException() {
        when(starshipRepository.findById(starshipId)).thenReturn(Optional.empty());

        var useCase = new GetStarshipUseCase(starshipRepository);

        assertThatThrownBy(() -> useCase.execute(starshipId))
                .isInstanceOf(StarshipNotFoundException.class);
    }

    @Test
    void differentId_throwsStarshipNotFoundException() {
        var otherId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        when(starshipRepository.findById(otherId)).thenReturn(Optional.empty());

        var useCase = new GetStarshipUseCase(starshipRepository);

        assertThatThrownBy(() -> useCase.execute(otherId))
                .isInstanceOf(StarshipNotFoundException.class);
    }
}
