package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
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
class ListPilotsUseCaseTest {

    @Mock
    private PilotRepository pilotRepository;

    @Test
    void returnsPilotListFromRepository() {
        var pilot1 = Pilot.create(UUID.randomUUID(), "Darth Vader", PilotRank.SITH);
        var pilot2 = Pilot.create(UUID.randomUUID(), "Moff Tarkin", PilotRank.OFFICER);
        when(pilotRepository.findAll()).thenReturn(List.of(pilot1, pilot2));

        var useCase = new ListPilotsUseCase(pilotRepository);
        var result = useCase.execute();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Pilot::getName).containsExactly("Darth Vader", "Moff Tarkin");
    }

    @Test
    void returnsEmptyList_notNull() {
        when(pilotRepository.findAll()).thenReturn(Collections.emptyList());

        var useCase = new ListPilotsUseCase(pilotRepository);
        var result = useCase.execute();

        assertThat(result).isNotNull().isEmpty();
    }
}
