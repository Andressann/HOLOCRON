package com.imperialfleet.auditor.integration;

import com.imperialfleet.auditor.infrastructure.web.dto.AssignPilotRequest;
import com.imperialfleet.auditor.infrastructure.web.dto.DecommissionStarshipRequest;
import com.imperialfleet.auditor.infrastructure.web.dto.PilotResponse;
import com.imperialfleet.auditor.infrastructure.web.dto.RegisterPilotRequest;
import com.imperialfleet.auditor.infrastructure.web.dto.RegisterStarshipRequest;
import com.imperialfleet.auditor.infrastructure.web.dto.StarshipResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class FleetIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    // -------------------------------------------------------------------------
    // Scenario 1: Register a starship and retrieve it (round trip)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /starships then GET /starships/{id} returns the same data")
    void registerStarship_andGetIt_roundTrip() {
        String uniqueName = "Executor-" + UUID.randomUUID();
        RegisterStarshipRequest request = new RegisterStarshipRequest(
                uniqueName, "Super Star Destroyer", "DESTROYER");

        ResponseEntity<StarshipResponse> createResponse = restTemplate.postForEntity(
                "/api/v1/starships", request, StarshipResponse.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        StarshipResponse created = createResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.id()).isNotNull();
        assertThat(created.status()).isEqualTo("ACTIVE");
        assertThat(created.name()).isEqualTo(uniqueName);

        ResponseEntity<StarshipResponse> getResponse = restTemplate.getForEntity(
                "/api/v1/starships/{id}", StarshipResponse.class, created.id());

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        StarshipResponse fetched = getResponse.getBody();
        assertThat(fetched).isNotNull();
        assertThat(fetched.id()).isEqualTo(created.id());
        assertThat(fetched.name()).isEqualTo(uniqueName);
        assertThat(fetched.model()).isEqualTo("Super Star Destroyer");
        assertThat(fetched.shipClass()).isEqualTo("DESTROYER");
        assertThat(fetched.status()).isEqualTo("ACTIVE");
    }

    // -------------------------------------------------------------------------
    // Scenario 2: Register pilot and assign to starship
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /pilots then POST /pilots/{id}/assign sets starshipId on pilot")
    void registerPilotAndAssignToStarship_happyPath() {
        // Register a CRUISER
        String starshipName = "Devastator-" + UUID.randomUUID();
        RegisterStarshipRequest starshipRequest = new RegisterStarshipRequest(
                starshipName, "Imperial I-class Star Destroyer", "CRUISER");
        ResponseEntity<StarshipResponse> starshipResponse = restTemplate.postForEntity(
                "/api/v1/starships", starshipRequest, StarshipResponse.class);
        assertThat(starshipResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID starshipId = starshipResponse.getBody().id();

        // Register an OFFICER
        String pilotName = "Tarkin-" + UUID.randomUUID();
        RegisterPilotRequest pilotRequest = new RegisterPilotRequest(pilotName, "OFFICER");
        ResponseEntity<PilotResponse> pilotResponse = restTemplate.postForEntity(
                "/api/v1/pilots", pilotRequest, PilotResponse.class);
        assertThat(pilotResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID pilotId = pilotResponse.getBody().id();

        // Assign pilot to starship
        AssignPilotRequest assignRequest = new AssignPilotRequest(starshipId.toString());
        ResponseEntity<PilotResponse> assignResponse = restTemplate.postForEntity(
                "/api/v1/pilots/{id}/assign", assignRequest, PilotResponse.class, pilotId);

        assertThat(assignResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        PilotResponse assigned = assignResponse.getBody();
        assertThat(assigned).isNotNull();
        assertThat(assigned.starshipId()).isEqualTo(starshipId);
    }

    // -------------------------------------------------------------------------
    // Scenario 3: BR-01 — CADET cannot be assigned to a DESTROYER → 422
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /pilots/{id}/assign returns 422 when CADET assigned to DESTROYER")
    void br01_cadetCannotBeAssignedToDestroyer_returns422() {
        // Register a DESTROYER
        String starshipName = "Chimaera-" + UUID.randomUUID();
        RegisterStarshipRequest starshipRequest = new RegisterStarshipRequest(
                starshipName, "Imperial I-class Star Destroyer", "DESTROYER");
        ResponseEntity<StarshipResponse> starshipResponse = restTemplate.postForEntity(
                "/api/v1/starships", starshipRequest, StarshipResponse.class);
        assertThat(starshipResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID starshipId = starshipResponse.getBody().id();

        // Register a CADET
        String pilotName = "Luke-" + UUID.randomUUID();
        RegisterPilotRequest pilotRequest = new RegisterPilotRequest(pilotName, "CADET");
        ResponseEntity<PilotResponse> pilotResponse = restTemplate.postForEntity(
                "/api/v1/pilots", pilotRequest, PilotResponse.class);
        assertThat(pilotResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID pilotId = pilotResponse.getBody().id();

        // Attempt to assign CADET to DESTROYER — must fail with 422
        AssignPilotRequest assignRequest = new AssignPilotRequest(starshipId.toString());
        ResponseEntity<String> assignResponse = restTemplate.postForEntity(
                "/api/v1/pilots/{id}/assign", assignRequest, String.class, pilotId);

        assertThat(assignResponse.getStatusCode().value()).isEqualTo(422);
    }

    // -------------------------------------------------------------------------
    // Scenario 4: Decommission starship and verify persisted status
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /starships/{id}/decommission sets status to DECOMMISSIONED")
    void decommissionStarship_thenGetIt_showsDecommissionedStatus() {
        // Register a FIGHTER
        String starshipName = "TIE-Advanced-" + UUID.randomUUID();
        RegisterStarshipRequest registerRequest = new RegisterStarshipRequest(
                starshipName, "TIE Advanced x1", "FIGHTER");
        ResponseEntity<StarshipResponse> createResponse = restTemplate.postForEntity(
                "/api/v1/starships", registerRequest, StarshipResponse.class);
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        UUID starshipId = createResponse.getBody().id();

        // Decommission the starship
        DecommissionStarshipRequest decommissionRequest = new DecommissionStarshipRequest(null);
        ResponseEntity<StarshipResponse> decommissionResponse = restTemplate.postForEntity(
                "/api/v1/starships/{id}/decommission", decommissionRequest, StarshipResponse.class, starshipId);

        assertThat(decommissionResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        StarshipResponse decommissioned = decommissionResponse.getBody();
        assertThat(decommissioned).isNotNull();
        assertThat(decommissioned.status()).isEqualTo("DECOMMISSIONED");

        // GET still returns 200 with DECOMMISSIONED status
        ResponseEntity<StarshipResponse> getResponse = restTemplate.getForEntity(
                "/api/v1/starships/{id}", StarshipResponse.class, starshipId);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().status()).isEqualTo("DECOMMISSIONED");
    }
}
