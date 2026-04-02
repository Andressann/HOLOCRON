package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.CreateStarshipCommand;
import com.imperialfleet.auditor.domain.exception.DomainValidationException;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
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
class CreateStarshipUseCaseTest {

    @Mock
    private StarshipRepository starshipRepository;

    private final UUID fixedUuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private final Supplier<UUID> uuidSupplier = () -> fixedUuid;

    @Test
    void happyPath_savesStarshipWithSuppliedUuidAndActiveStatus() {
        var command = new CreateStarshipCommand("Executor", "Imperial-I", "DESTROYER");
        var expectedStarship = Starship.create(fixedUuid, "Executor", "Imperial-I", ShipClass.DESTROYER);
        when(starshipRepository.save(any(Starship.class))).thenReturn(expectedStarship);

        var useCase = new CreateStarshipUseCase(starshipRepository, uuidSupplier);
        var result = useCase.execute(command);

        assertThat(result.getId()).isEqualTo(fixedUuid);
        assertThat(result.getName()).isEqualTo("Executor");
        assertThat(result.getModel()).isEqualTo("Imperial-I");
        assertThat(result.getShipClass()).isEqualTo(ShipClass.DESTROYER);
        assertThat(result.getStatus()).isEqualTo(StarshipStatus.ACTIVE);
    }

    @Test
    void happyPath_createsCruiserClass() {
        var command = new CreateStarshipCommand("Devastator", "Venator", "CRUISER");
        var expectedStarship = Starship.create(fixedUuid, "Devastator", "Venator", ShipClass.CRUISER);
        when(starshipRepository.save(any(Starship.class))).thenReturn(expectedStarship);

        var useCase = new CreateStarshipUseCase(starshipRepository, uuidSupplier);
        var result = useCase.execute(command);

        assertThat(result.getShipClass()).isEqualTo(ShipClass.CRUISER);
    }

    @Test
    void happyPath_createsFighterClass() {
        var command = new CreateStarshipCommand("TIE-Advanced", "TIE", "FIGHTER");
        var expectedStarship = Starship.create(fixedUuid, "TIE-Advanced", "TIE", ShipClass.FIGHTER);
        when(starshipRepository.save(any(Starship.class))).thenReturn(expectedStarship);

        var useCase = new CreateStarshipUseCase(starshipRepository, uuidSupplier);
        var result = useCase.execute(command);

        assertThat(result.getShipClass()).isEqualTo(ShipClass.FIGHTER);
    }

    @Test
    void invalidShipClass_throwsDomainValidationException() {
        var command = new CreateStarshipCommand("Executor", "Imperial-I", "BATTLESHIP");

        var useCase = new CreateStarshipUseCase(starshipRepository, uuidSupplier);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(DomainValidationException.class);
    }

    @Test
    void nullShipClass_throwsDomainValidationException() {
        var command = new CreateStarshipCommand("Executor", "Imperial-I", null);

        var useCase = new CreateStarshipUseCase(starshipRepository, uuidSupplier);

        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOf(DomainValidationException.class);
    }
}
