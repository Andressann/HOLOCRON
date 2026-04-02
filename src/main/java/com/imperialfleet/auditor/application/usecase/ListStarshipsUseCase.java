package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class ListStarshipsUseCase {

    private final StarshipRepository starshipRepository;

    public ListStarshipsUseCase(StarshipRepository starshipRepository) {
        this.starshipRepository = starshipRepository;
    }

    @Transactional(readOnly = true)
    public List<Starship> execute() {
        return starshipRepository.findAll();
    }
}
