package com.imperialfleet.auditor.domain.port;

import com.imperialfleet.auditor.domain.model.Starship;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StarshipRepository {

    Starship save(Starship starship);

    Optional<Starship> findById(UUID id);

    List<Starship> findAll();
}
