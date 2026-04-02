package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.domain.exception.StarshipNotFoundException;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetStarshipUseCase {

    private final StarshipRepository starshipRepository;

    public GetStarshipUseCase(StarshipRepository starshipRepository) {
        this.starshipRepository = starshipRepository;
    }

    @Transactional(readOnly = true)
    public Starship execute(UUID id) {
        return starshipRepository.findById(id)
                .orElseThrow(() -> new StarshipNotFoundException(id));
    }
}
