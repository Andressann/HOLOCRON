package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListStarshipsUseCaseTest {

    @Mock
    private StarshipRepository starshipRepository;

    @Test
    void returnsListFromRepository() {
        var starship1 = new Starship(UUID.randomUUID(), "Executor", "Imperial-I", ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        var starship2 = new Starship(UUID.randomUUID(), "Devastator", "Venator", ShipClass.CRUISER, StarshipStatus.INACTIVE);
        when(starshipRepository.findAll()).thenReturn(List.of(starship1, starship2));

        var useCase = new ListStarshipsUseCase(starshipRepository);
        var result = useCase.execute();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Starship::getName).containsExactly("Executor", "Devastator");
    }

    @Test
    void returnsEmptyList_notNull() {
        when(starshipRepository.findAll()).thenReturn(Collections.emptyList());

        var useCase = new ListStarshipsUseCase(starshipRepository);
        var result = useCase.execute();

        assertThat(result).isNotNull().isEmpty();
    }
}
