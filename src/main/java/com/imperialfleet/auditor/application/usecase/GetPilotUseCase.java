package com.imperialfleet.auditor.application.usecase;

import com.imperialfleet.auditor.domain.exception.PilotNotFoundException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetPilotUseCase {

    private final PilotRepository pilotRepository;

    public GetPilotUseCase(PilotRepository pilotRepository) {
        this.pilotRepository = pilotRepository;
    }

    @Transactional(readOnly = true)
    public Pilot execute(UUID id) {
        return pilotRepository.findById(id)
                .orElseThrow(() -> new PilotNotFoundException(id));
    }
}
