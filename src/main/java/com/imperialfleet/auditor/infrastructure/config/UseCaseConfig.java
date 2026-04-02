package com.imperialfleet.auditor.infrastructure.config;

import com.imperialfleet.auditor.application.usecase.AssignPilotToStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.CreatePilotUseCase;
import com.imperialfleet.auditor.application.usecase.CreateStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.GetPilotUseCase;
import com.imperialfleet.auditor.application.usecase.GetStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.ListPilotsUseCase;
import com.imperialfleet.auditor.application.usecase.ListStarshipsUseCase;
import com.imperialfleet.auditor.application.usecase.UnassignPilotFromStarshipUseCase;
import com.imperialfleet.auditor.application.usecase.UpdateStarshipStatusUseCase;
import com.imperialfleet.auditor.domain.port.AuditLogPort;
import com.imperialfleet.auditor.domain.port.PilotRepository;
import com.imperialfleet.auditor.domain.port.StarshipRepository;
import com.imperialfleet.auditor.domain.service.AssignPilotDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;
import java.util.function.Supplier;

@Configuration
public class UseCaseConfig {

    @Bean
    public AssignPilotDomainService assignPilotDomainService() {
        return new AssignPilotDomainService();
    }

    @Bean
    public CreateStarshipUseCase createStarshipUseCase(StarshipRepository starshipRepository,
                                                        Supplier<UUID> uuidSupplier) {
        return new CreateStarshipUseCase(starshipRepository, uuidSupplier);
    }

    @Bean
    public GetStarshipUseCase getStarshipUseCase(StarshipRepository starshipRepository) {
        return new GetStarshipUseCase(starshipRepository);
    }

    @Bean
    public ListStarshipsUseCase listStarshipsUseCase(StarshipRepository starshipRepository) {
        return new ListStarshipsUseCase(starshipRepository);
    }

    @Bean
    public UpdateStarshipStatusUseCase updateStarshipStatusUseCase(StarshipRepository starshipRepository) {
        return new UpdateStarshipStatusUseCase(starshipRepository);
    }

    @Bean
    public CreatePilotUseCase createPilotUseCase(PilotRepository pilotRepository,
                                                  Supplier<UUID> uuidSupplier) {
        return new CreatePilotUseCase(pilotRepository, uuidSupplier);
    }

    @Bean
    public GetPilotUseCase getPilotUseCase(PilotRepository pilotRepository) {
        return new GetPilotUseCase(pilotRepository);
    }

    @Bean
    public ListPilotsUseCase listPilotsUseCase(PilotRepository pilotRepository) {
        return new ListPilotsUseCase(pilotRepository);
    }

    @Bean
    public AssignPilotToStarshipUseCase assignPilotToStarshipUseCase(PilotRepository pilotRepository,
                                                                      StarshipRepository starshipRepository,
                                                                      AssignPilotDomainService assignPilotDomainService,
                                                                      AuditLogPort auditLogPort,
                                                                      Supplier<UUID> uuidSupplier) {
        return new AssignPilotToStarshipUseCase(
                pilotRepository, starshipRepository, assignPilotDomainService, auditLogPort, uuidSupplier);
    }

    @Bean
    public UnassignPilotFromStarshipUseCase unassignPilotFromStarshipUseCase(PilotRepository pilotRepository,
                                                                              AuditLogPort auditLogPort,
                                                                              Supplier<UUID> uuidSupplier) {
        return new UnassignPilotFromStarshipUseCase(pilotRepository, auditLogPort, uuidSupplier);
    }
}
