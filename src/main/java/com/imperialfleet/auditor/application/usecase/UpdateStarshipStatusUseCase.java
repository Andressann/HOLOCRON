package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.application.command.UpdateStarshipStatusCommand;
import com.imperialfleet.auditor.domain.exception.DomainValidationException;
import com.imperialfleet.auditor.domain.exception.StarshipNotFoundException;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
import org.springframework.transaction.annotation.Transactional;

public class UpdateStarshipStatusUseCase {

    private final StarshipRepository starshipRepository;

    public UpdateStarshipStatusUseCase(StarshipRepository starshipRepository) {
        this.starshipRepository = starshipRepository;
    }

    @Transactional
    public Starship execute(UpdateStarshipStatusCommand command) {
        Starship starship = starshipRepository.findById(command.starshipId())
                .orElseThrow(() -> new StarshipNotFoundException(command.starshipId()));

        StarshipStatus newStatus = parseStatus(command.newStatus());

        if (starship.getStatus() == StarshipStatus.DECOMMISSIONED && newStatus == StarshipStatus.ACTIVE) {
            throw new DomainValidationException("decommissioned starship cannot be reactivated");
        }

        starship.updateStatus(newStatus);
        return starshipRepository.save(starship);
    }

    private StarshipStatus parseStatus(String raw) {
        if (raw == null) {
            throw new DomainValidationException("Status must not be null");
        }
        try {
            return StarshipStatus.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DomainValidationException("Invalid starship status: " + raw);
        }
    }
}
