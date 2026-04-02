package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class ListPilotsUseCase {

    private final PilotRepository pilotRepository;

    public ListPilotsUseCase(PilotRepository pilotRepository) {
        this.pilotRepository = pilotRepository;
    }

    @Transactional(readOnly = true)
    public List<Pilot> execute() {
        return pilotRepository.findAll();
    }
}
