package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.CreatePilotCommand;
import com.imperialfleet.auditor.domain.exception.DomainValidationException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.function.Supplier;

public class CreatePilotUseCase {

    private final PilotRepository pilotRepository;
    private final Supplier<UUID> uuidSupplier;

    public CreatePilotUseCase(PilotRepository pilotRepository, Supplier<UUID> uuidSupplier) {
        this.pilotRepository = pilotRepository;
        this.uuidSupplier = uuidSupplier;
    }

    @Transactional
    public Pilot execute(CreatePilotCommand command) {
        PilotRank rank = parseRank(command.rank());
        UUID id = uuidSupplier.get();
        Pilot pilot = Pilot.create(id, command.name(), rank);
        return pilotRepository.save(pilot);
    }

    private PilotRank parseRank(String raw) {
        if (raw == null) {
            throw new DomainValidationException("Pilot rank must not be null");
        }
        try {
            return PilotRank.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DomainValidationException("Invalid pilot rank: " + raw);
        }
    }
}
