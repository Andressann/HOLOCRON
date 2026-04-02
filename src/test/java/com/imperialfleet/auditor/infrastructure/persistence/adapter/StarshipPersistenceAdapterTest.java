package com.imperialfleet.auditor.infrastructure.persistence.adapter;

import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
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

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class StarshipPersistenceAdapterTest {

    @Autowired
    StarshipJpaRepository jpaRepository;

    @Autowired
    PilotJpaRepository pilotJpaRepository;

    StarshipPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new StarshipPersistenceAdapter(jpaRepository);
        pilotJpaRepository.deleteAll();
        jpaRepository.deleteAll();
    }

    @Test
    @DisplayName("save then findById returns same data (round-trip)")
    void saveAndFindById_roundTrip() {
        UUID id = UUID.randomUUID();
        Starship starship = new Starship(id, "Executor", "Super Star Destroyer",
                ShipClass.DESTROYER, StarshipStatus.ACTIVE);

        adapter.save(starship);

        Optional<Starship> found = adapter.findById(id);

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(id);
        assertThat(found.get().getName()).isEqualTo("Executor");
        assertThat(found.get().getModel()).isEqualTo("Super Star Destroyer");
        assertThat(found.get().getShipClass()).isEqualTo(ShipClass.DESTROYER);
        assertThat(found.get().getStatus()).isEqualTo(StarshipStatus.ACTIVE);
    }

    @Test
    @DisplayName("findById with unknown UUID returns Optional.empty()")
    void findById_unknownId_returnsEmpty() {
        Optional<Starship> found = adapter.findById(UUID.randomUUID());

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("findAll returns all saved starships")
    void findAll_returnsAllSaved() {
        Starship s1 = new Starship(UUID.randomUUID(), "Executor", "Super Star Destroyer",
                ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        Starship s2 = new Starship(UUID.randomUUID(), "Devastator", "Imperial I-class",
                ShipClass.CRUISER, StarshipStatus.ACTIVE);

        adapter.save(s1);
        adapter.save(s2);

        List<Starship> all = adapter.findAll();

        assertThat(all).hasSize(2);
        assertThat(all).extracting(Starship::getName)
                .containsExactlyInAnyOrder("Executor", "Devastator");
    }

    @Test
    @DisplayName("saving same starship twice (update) results in one record")
    void save_sameIdTwice_upserts() {
        UUID id = UUID.randomUUID();
        Starship original = new Starship(id, "Executor", "Super Star Destroyer",
                ShipClass.DESTROYER, StarshipStatus.ACTIVE);
        adapter.save(original);

        Starship updated = new Starship(id, "Executor", "Super Star Destroyer",
                ShipClass.DESTROYER, StarshipStatus.DECOMMISSIONED);
        adapter.save(updated);

        List<Starship> all = adapter.findAll();
        assertThat(all).hasSize(1);

        Optional<Starship> found = adapter.findById(id);
        assertThat(found).isPresent();
        assertThat(found.get().getStatus()).isEqualTo(StarshipStatus.DECOMMISSIONED);
    }
}
