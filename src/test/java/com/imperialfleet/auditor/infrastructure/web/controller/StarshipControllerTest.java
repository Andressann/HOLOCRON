package com.imperialfleet.auditor.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.imperialfleet.auditor.application.command.CreateStarshipCommand;
import com.imperialfleet.auditor.application.command.UpdateStarshipStatusCommand;
import com.imperialfleet.auditor.application.usecase.CreateStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.GetStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.ListStarshipsUseCase;
import com.imperialfleet.auditor.application.usecase.UpdateStarshipStatusUseCase;
import com.imperialfleet.auditor.domain.exception.StarshipNotFoundException;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.domain.valueobject.ShipClass;
import com.imperialfleet.auditor.domain.valueobject.StarshipStatus;
import com.imperialfleet.auditor.infrastructure.web.GlobalExceptionHandler;
import com.imperialfleet.auditor.infrastructure.web.dto.RegisterStarshipRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({StarshipController.class, GlobalExceptionHandler.class})
class StarshipControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    CreateStarshipUseCase createStarshipUseCase;

    @MockitoBean
    GetStarshipUseCase getStarshipUseCase;

    @MockitoBean
    ListStarshipsUseCase listStarshipsUseCase;

    @MockitoBean
    UpdateStarshipStatusUseCase updateStarshipStatusUseCase;

    @Test
    @DisplayName("POST / creates starship and returns 201 with body")
    void postStarship_returns201AndBody() throws Exception {
        UUID id = UUID.randomUUID();
        Starship starship = new Starship(id, "Executor", "Super Star Destroyer",
                ShipClass.DESTROYER, StarshipStatus.ACTIVE);

        when(createStarshipUseCase.execute(any(CreateStarshipCommand.class))).thenReturn(starship);

        RegisterStarshipRequest request = new RegisterStarshipRequest("Executor", "Super Star Destroyer", "DESTROYER");

        mockMvc.perform(post("/api/v1/starships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Executor"))
                .andExpect(jsonPath("$.model").value("Super Star Destroyer"))
                .andExpect(jsonPath("$.shipClass").value("DESTROYER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("GET /{id} returns 200 with starship body")
    void getById_returns200AndBody() throws Exception {
        UUID id = UUID.randomUUID();
        Starship starship = new Starship(id, "Devastator", "Imperial I-class",
                ShipClass.CRUISER, StarshipStatus.ACTIVE);

        when(getStarshipUseCase.execute(id)).thenReturn(starship);

        mockMvc.perform(get("/api/v1/starships/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Devastator"))
                .andExpect(jsonPath("$.model").value("Imperial I-class"))
                .andExpect(jsonPath("$.shipClass").value("CRUISER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("GET / returns 200 with array of starships")
    void listAll_returns200AndArray() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        List<Starship> starships = List.of(
                new Starship(id1, "Executor", "Super Star Destroyer", ShipClass.DESTROYER, StarshipStatus.ACTIVE),
                new Starship(id2, "Devastator", "Imperial I-class", ShipClass.CRUISER, StarshipStatus.ACTIVE)
        );

        when(listStarshipsUseCase.execute()).thenReturn(starships);

        mockMvc.perform(get("/api/v1/starships"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Executor"))
                .andExpect(jsonPath("$[1].name").value("Devastator"));
    }

    @Test
    @DisplayName("POST /{id}/decommission returns 200 with DECOMMISSIONED status")
    void decommission_returns200WithDecommissionedStatus() throws Exception {
        UUID id = UUID.randomUUID();
        Starship decommissioned = new Starship(id, "Executor", "Super Star Destroyer",
                ShipClass.DESTROYER, StarshipStatus.DECOMMISSIONED);

        when(updateStarshipStatusUseCase.execute(any(UpdateStarshipStatusCommand.class))).thenReturn(decommissioned);

        mockMvc.perform(post("/api/v1/starships/{id}/decommission", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"End of service\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.status").value("DECOMMISSIONED"));
    }

    @Test
    @DisplayName("GET /{id} with unknown id returns 404")
    void getById_unknownId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(getStarshipUseCase.execute(id)).thenThrow(new StarshipNotFoundException(id));

        mockMvc.perform(get("/api/v1/starships/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("STARSHIP_NOT_FOUND"));
    }

    @Test
    @DisplayName("POST / with invalid shipClass returns 400")
    void postStarship_invalidShipClass_returns400() throws Exception {
        when(createStarshipUseCase.execute(any(CreateStarshipCommand.class)))
                .thenThrow(new com.imperialfleet.auditor.domain.exception.DomainValidationException("Invalid ship class: UNKNOWN"));

        RegisterStarshipRequest request = new RegisterStarshipRequest("Executor", "Super Star Destroyer", "UNKNOWN");

        mockMvc.perform(post("/api/v1/starships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
