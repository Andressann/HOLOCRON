package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.CreateStarshipCommand;
import com.imperialfleet.auditor.domain.exception.DomainValidationException;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.function.Supplier;

public class CreateStarshipUseCase {

    private final StarshipRepository starshipRepository;
    private final Supplier<UUID> uuidSupplier;

    public CreateStarshipUseCase(StarshipRepository starshipRepository, Supplier<UUID> uuidSupplier) {
        this.starshipRepository = starshipRepository;
        this.uuidSupplier = uuidSupplier;
    }

    @Transactional
    public Starship execute(CreateStarshipCommand command) {
        ShipClass shipClass = parseShipClass(command.shipClass());
        UUID id = uuidSupplier.get();
        Starship starship = Starship.create(id, command.name(), command.model(), shipClass);
        return starshipRepository.save(starship);
    }

    private ShipClass parseShipClass(String raw) {
        if (raw == null) {
            throw new DomainValidationException("Ship class must not be null");
        }
        try {
            return ShipClass.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DomainValidationException("Invalid ship class: " + raw);
        }
    }
}
