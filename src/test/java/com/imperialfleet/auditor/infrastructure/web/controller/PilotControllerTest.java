package com.imperialfleet.auditor.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.imperialfleet.auditor.application.command.AssignPilotCommand;
import com.imperialfleet.auditor.application.command.CreatePilotCommand;
import com.imperialfleet.auditor.application.command.UnassignPilotCommand;
import com.imperialfleet.auditor.application.usecase.AssignPilotToStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.CreatePilotUseCase;
import com.imperialfleet.auditor.application.usecase.GetPilotUseCase;
import com.imperialfleet.auditor.application.usecase.ListPilotsUseCase;
import com.imperialfleet.auditor.application.usecase.UnassignPilotFromStarshipUseCase;
import com.imperialfleet.auditor.domain.exception.PilotNotFoundException;
import com.imperialfleet.auditor.domain.exception.RankRestrictionException;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.domain.valueobject.PilotRank;
import com.imperialfleet.auditor.infrastructure.web.GlobalExceptionHandler;
import com.imperialfleet.auditor.infrastructure.web.dto.AssignPilotRequest;
import com.imperialfleet.auditor.infrastructure.web.dto.RegisterPilotRequest;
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

@WebMvcTest({PilotController.class, GlobalExceptionHandler.class})
class PilotControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    CreatePilotUseCase createPilotUseCase;

    @MockitoBean
    GetPilotUseCase getPilotUseCase;

    @MockitoBean
    ListPilotsUseCase listPilotsUseCase;

    @MockitoBean
    AssignPilotToStarshipUseCase assignPilotToStarshipUseCase;

    @MockitoBean
    UnassignPilotFromStarshipUseCase unassignPilotFromStarshipUseCase;

    @Test
    @DisplayName("POST / creates pilot and returns 201 with body")
    void postPilot_returns201AndBody() throws Exception {
        UUID id = UUID.randomUUID();
        Pilot pilot = new Pilot(id, "Darth Vader", PilotRank.SITH, null);

        when(createPilotUseCase.execute(any(CreatePilotCommand.class))).thenReturn(pilot);

        RegisterPilotRequest request = new RegisterPilotRequest("Darth Vader", "SITH");

        mockMvc.perform(post("/api/v1/pilots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Darth Vader"))
                .andExpect(jsonPath("$.rank").value("SITH"))
                .andExpect(jsonPath("$.starshipId").value((Object) null));
    }

    @Test
    @DisplayName("GET /{id} returns 200 with pilot body")
    void getById_returns200AndBody() throws Exception {
        UUID id = UUID.randomUUID();
        Pilot pilot = new Pilot(id, "Han Solo", PilotRank.OFFICER, null);

        when(getPilotUseCase.execute(id)).thenReturn(pilot);

        mockMvc.perform(get("/api/v1/pilots/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Han Solo"))
                .andExpect(jsonPath("$.rank").value("OFFICER"));
    }

    @Test
    @DisplayName("GET / returns 200 with array of pilots")
    void listAll_returns200AndArray() throws Exception {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        List<Pilot> pilots = List.of(
                new Pilot(id1, "Darth Vader", PilotRank.SITH, null),
                new Pilot(id2, "Han Solo", PilotRank.OFFICER, null)
        );

        when(listPilotsUseCase.execute()).thenReturn(pilots);

        mockMvc.perform(get("/api/v1/pilots"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Darth Vader"))
                .andExpect(jsonPath("$[1].name").value("Han Solo"));
    }

    @Test
    @DisplayName("POST /{id}/assign returns 200 with starshipId set")
    void assign_returns200WithStarshipId() throws Exception {
        UUID pilotId = UUID.randomUUID();
        UUID starshipId = UUID.randomUUID();
        Pilot assignedPilot = new Pilot(pilotId, "Darth Vader", PilotRank.SITH, starshipId);

        when(assignPilotToStarshipUseCase.execute(any(AssignPilotCommand.class))).thenReturn(assignedPilot);

        AssignPilotRequest request = new AssignPilotRequest(starshipId.toString());

        mockMvc.perform(post("/api/v1/pilots/{id}/assign", pilotId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pilotId.toString()))
                .andExpect(jsonPath("$.starshipId").value(starshipId.toString()));
    }

    @Test
    @DisplayName("POST /{id}/unassign returns 200 with starshipId null")
    void unassign_returns200WithNullStarshipId() throws Exception {
        UUID pilotId = UUID.randomUUID();
        Pilot unassignedPilot = new Pilot(pilotId, "Darth Vader", PilotRank.SITH, null);

        when(unassignPilotFromStarshipUseCase.execute(any(UnassignPilotCommand.class))).thenReturn(unassignedPilot);

        mockMvc.perform(post("/api/v1/pilots/{id}/unassign", pilotId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(pilotId.toString()))
                .andExpect(jsonPath("$.starshipId").value((Object) null));
    }

    @Test
    @DisplayName("POST /{id}/assign CADET to DESTROYER returns 422")
    void assign_cadetToDestroyer_returns422() throws Exception {
        UUID pilotId = UUID.randomUUID();
        UUID starshipId = UUID.randomUUID();

        when(assignPilotToStarshipUseCase.execute(any(AssignPilotCommand.class)))
                .thenThrow(new RankRestrictionException("CADET rank cannot operate a DESTROYER"));

        AssignPilotRequest request = new AssignPilotRequest(starshipId.toString());

        mockMvc.perform(post("/api/v1/pilots/{id}/assign", pilotId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.error").value("RANK_RESTRICTION"));
    }

    @Test
    @DisplayName("GET /{id} with unknown pilot id returns 404")
    void getById_unknownId_returns404() throws Exception {
        UUID id = UUID.randomUUID();
        when(getPilotUseCase.execute(id)).thenThrow(new PilotNotFoundException(id));

        mockMvc.perform(get("/api/v1/pilots/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("PILOT_NOT_FOUND"));
    }
}
