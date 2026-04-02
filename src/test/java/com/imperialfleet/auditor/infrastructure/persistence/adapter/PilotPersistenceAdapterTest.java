package com.imperialfleet.auditor.infrastructure.persistence.adapter;

import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
import com.imperialfleet.auditor.infrastructure.persistence.entity.StarshipJpaEntity;
import com.imperialfleet.auditor.infrastructure.persistence.mapper.StarshipMapper;
import com.imperialfleet.auditor.infrastructure.persistence.repository.PilotJpaRepository;
import com.imperialfleet.auditor.infrastructure.persistence.repository.StarshipJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

import com.imperialfleet.auditor.domain.model.Starship;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PilotPersistenceAdapterTest {

    @Autowired
    PilotJpaRepository pilotJpaRepository;

    @Autowired
    StarshipJpaRepository starshipJpaRepository;

    PilotPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new PilotPersistenceAdapter(pilotJpaRepository);
        pilotJpaRepository.deleteAll();
        starshipJpaRepository.deleteAll();
    }

    @Test
    @DisplayName("save unassigned pilot then findById returns round-trip with null starshipId")
    void saveUnassignedPilot_roundTrip() {
        UUID id = UUID.randomUUID();
        Pilot pilot = Pilot.create(id, "Darth Vader", PilotRank.SITH);

        adapter.save(pilot);

        Optional<Pilot> found = adapter.findById(id);

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(id);
        assertThat(found.get().getName()).isEqualTo("Darth Vader");
        assertThat(found.get().getRank()).isEqualTo(PilotRank.SITH);
        assertThat(found.get().getStarshipId()).isNull();
        assertThat(found.get().isAssigned()).isFalse();
    }

    @Test
    @DisplayName("save pilot with starshipId preserves the FK in round-trip")
    void savePilotWithStarshipId_roundTrip() {
        // Must save parent starship first to satisfy FK constraint
        UUID starshipId = UUID.randomUUID();
        Starship starship = new Starship(starshipId, "Executor", "Super Star Destroyer",
                ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        starshipJpaRepository.save(StarshipMapper.toJpaEntity(starship));

        UUID pilotId = UUID.randomUUID();
        Pilot pilot = new Pilot(pilotId, "Darth Vader", PilotRank.SITH, starshipId);
        adapter.save(pilot);

        Optional<Pilot> found = adapter.findById(pilotId);

        assertThat(found).isPresent();
        assertThat(found.get().getStarshipId()).isEqualTo(starshipId);
        assertThat(found.get().isAssigned()).isTrue();
    }

    @Test
    @DisplayName("findById with unknown UUID returns Optional.empty()")
    void findById_unknownId_returnsEmpty() {
        Optional<Pilot> found = adapter.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll returns all saved pilots")
    void findAll_returnsAllSaved() {
        Pilot p1 = Pilot.create(UUID.randomUUID(), "Darth Vader", PilotRank.SITH);
        Pilot p2 = Pilot.create(UUID.randomUUID(), "Luke Skywalker", PilotRank.OFFICER);
        Pilot p3 = Pilot.create(UUID.randomUUID(), "Wedge Antilles", PilotRank.CADET);

        adapter.save(p1);
        adapter.save(p2);
        adapter.save(p3);

        List<Pilot> all = adapter.findAll();

        assertThat(all).hasSize(3);
        assertThat(all).extracting(Pilot::getName)
                .containsExactlyInAnyOrder("Darth Vader", "Luke Skywalker", "Wedge Antilles");
    }
}
