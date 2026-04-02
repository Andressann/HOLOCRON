package com.imperialfleet.auditor.infrastructure.web.controller;

import com.imperialfleet.auditor.application.command.CreateStarshipCommand;
import com.imperialfleet.auditor.application.command.UpdateStarshipStatusCommand;
import com.imperialfleet.auditor.application.usecase.CreateStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.GetStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.ListStarshipsUseCase;
import com.imperialfleet.auditor.application.usecase.UpdateStarshipStatusUseCase;
import com.imperialfleet.auditor.domain.model.Starship;
import com.imperialfleet.auditor.infrastructure.web.dto.DecommissionStarshipRequest;
import com.imperialfleet.auditor.infrastructure.web.dto.RegisterStarshipRequest;
import com.imperialfleet.auditor.infrastructure.web.dto.StarshipDtoMapper;
import com.imperialfleet.auditor.infrastructure.web.dto.StarshipResponse;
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
@RequestMapping("/api/v1/starships")
public class StarshipController {

    private final CreateStarshipUseCase createStarshipUseCase;
    private final GetStarshipUseCase getStarshipUseCase;
    private final ListStarshipsUseCase listStarshipsUseCase;
    private final UpdateStarshipStatusUseCase updateStarshipStatusUseCase;

    public StarshipController(
            CreateStarshipUseCase createStarshipUseCase,
            GetStarshipUseCase getStarshipUseCase,
            ListStarshipsUseCase listStarshipsUseCase,
            UpdateStarshipStatusUseCase updateStarshipStatusUseCase) {
        this.createStarshipUseCase = createStarshipUseCase;
        this.getStarshipUseCase = getStarshipUseCase;
        this.listStarshipsUseCase = listStarshipsUseCase;
        this.updateStarshipStatusUseCase = updateStarshipStatusUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StarshipResponse register(@RequestBody RegisterStarshipRequest request) {
        CreateStarshipCommand command = new CreateStarshipCommand(
                request.name(),
                request.model(),
                request.shipClass()
        );
        Starship starship = createStarshipUseCase.execute(command);
        return StarshipDtoMapper.toResponse(starship);
    }

    @GetMapping("/{id}")
    public StarshipResponse getById(@PathVariable UUID id) {
        Starship starship = getStarshipUseCase.execute(id);
        return StarshipDtoMapper.toResponse(starship);
    }

    @GetMapping
    public List<StarshipResponse> listAll() {
        return listStarshipsUseCase.execute().stream()
                .map(StarshipDtoMapper::toResponse)
                .toList();
    }

    @PostMapping("/{id}/decommission")
    public StarshipResponse decommission(
            @PathVariable UUID id,
            @RequestBody(required = false) DecommissionStarshipRequest request) {
        UpdateStarshipStatusCommand command = new UpdateStarshipStatusCommand(id, "DECOMMISSIONED");
        Starship starship = updateStarshipStatusUseCase.execute(command);
        return StarshipDtoMapper.toResponse(starship);
    }
}
