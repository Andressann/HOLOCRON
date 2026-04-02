package com.imperialfleet.auditor.domain.port;

import com.imperialfleet.auditor.domain.model.Pilot;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PilotRepository {

    Pilot save(Pilot pilot);

    Optional<Pilot> findById(UUID id);

    List<Pilot> findAll();
}
