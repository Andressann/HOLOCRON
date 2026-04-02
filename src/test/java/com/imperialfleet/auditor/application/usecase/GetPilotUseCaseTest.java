package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.domain.exception.PilotNotFoundException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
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
class GetPilotUseCaseTest {

    @Mock
    private PilotRepository pilotRepository;

    private final UUID pilotId = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Test
    void found_returnsPilot() {
        var pilot = Pilot.create(pilotId, "Darth Vader", PilotRank.SITH);
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.of(pilot));

        var useCase = new GetPilotUseCase(pilotRepository);
        var result = useCase.execute(pilotId);

        assertThat(result.getId()).isEqualTo(pilotId);
        assertThat(result.getName()).isEqualTo("Darth Vader");
        assertThat(result.getRank()).isEqualTo(PilotRank.SITH);
    }

    @Test
    void notFound_throwsPilotNotFoundException() {
        when(pilotRepository.findById(pilotId)).thenReturn(Optional.empty());

        var useCase = new GetPilotUseCase(pilotRepository);

        assertThatThrownBy(() -> useCase.execute(pilotId))
                .isInstanceOf(PilotNotFoundException.class);
    }

    @Test
    void differentId_throwsPilotNotFoundException() {
        var otherId = UUID.fromString("00000000-0000-0000-0000-000000000099");
        when(pilotRepository.findById(otherId)).thenReturn(Optional.empty());

        var useCase = new GetPilotUseCase(pilotRepository);

        assertThatThrownBy(() -> useCase.execute(otherId))
                .isInstanceOf(PilotNotFoundException.class);
    }
}
