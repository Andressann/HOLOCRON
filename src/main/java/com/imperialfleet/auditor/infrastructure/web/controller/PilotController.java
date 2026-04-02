package com.imperialfleet.auditor.infrastructure.web.controller;

import com.imperialfleet.auditor.application.command.AssignPilotCommand;
import com.imperialfleet.auditor.application.command.CreatePilotCommand;
import com.imperialfleet.auditor.application.command.UnassignPilotCommand;
import com.imperialfleet.auditor.application.usecase.AssignPilotToStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.CreatePilotUseCase;
import com.imperialfleet.auditor.application.usecase.GetPilotUseCase;
import com.imperialfleet.auditor.application.usecase.ListPilotsUseCase;
import com.imperialfleet.auditor.application.usecase.UnassignPilotFromStarshipUseCase;
import com.imperialfleet.auditor.domain.model.Pilot;
import com.imperialfleet.auditor.infrastructure.web.dto.AssignPilotRequest;
import com.imperialfleet.auditor.infrastructure.web.dto.PilotDtoMapper;
import com.imperialfleet.auditor.infrastructure.web.dto.PilotResponse;
import com.imperialfleet.auditor.infrastructure.web.dto.RegisterPilotRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/pilots")
public class PilotController {

    private final CreatePilotUseCase createPilotUseCase;
    private final GetPilotUseCase getPilotUseCase;
    private final ListPilotsUseCase listPilotsUseCase;
    private final AssignPilotToStarshipUseCase assignPilotToStarshipUseCase;
    private final UnassignPilotFromStarshipUseCase unassignPilotFromStarshipUseCase;

    public PilotController(
            CreatePilotUseCase createPilotUseCase,
            GetPilotUseCase getPilotUseCase,
            ListPilotsUseCase listPilotsUseCase,
            AssignPilotToStarshipUseCase assignPilotToStarshipUseCase,
            UnassignPilotFromStarshipUseCase unassignPilotFromStarshipUseCase) {
        this.createPilotUseCase = createPilotUseCase;
        this.getPilotUseCase = getPilotUseCase;
        this.listPilotsUseCase = listPilotsUseCase;
        this.assignPilotToStarshipUseCase = assignPilotToStarshipUseCase;
        this.unassignPilotFromStarshipUseCase = unassignPilotFromStarshipUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PilotResponse register(@RequestBody RegisterPilotRequest request) {
        CreatePilotCommand command = new CreatePilotCommand(request.name(), request.rank());
        Pilot pilot = createPilotUseCase.execute(command);
        return PilotDtoMapper.toResponse(pilot);
    }

    @GetMapping("/{id}")
    public PilotResponse getById(@PathVariable UUID id) {
        Pilot pilot = getPilotUseCase.execute(id);
        return PilotDtoMapper.toResponse(pilot);
    }

    @GetMapping
    public List<PilotResponse> listAll() {
        return listPilotsUseCase.execute().stream()
                .map(PilotDtoMapper::toResponse)
                .toList();
    }

    @PostMapping("/{id}/assign")
    public PilotResponse assign(@PathVariable UUID id, @RequestBody AssignPilotRequest request) {
        AssignPilotCommand command = new AssignPilotCommand(id, UUID.fromString(request.starshipId()));
        Pilot pilot = assignPilotToStarshipUseCase.execute(command);
        return PilotDtoMapper.toResponse(pilot);
    }

    @PostMapping("/{id}/unassign")
    public PilotResponse unassign(@PathVariable UUID id) {
        UnassignPilotCommand command = new UnassignPilotCommand(id);
        Pilot pilot = unassignPilotFromStarshipUseCase.execute(command);
        return PilotDtoMapper.toResponse(pilot);
    }
}
