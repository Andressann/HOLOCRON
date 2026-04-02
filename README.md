# Imperial Fleet Auditor

Sistema de gestión y auditoría de la Flota Imperial. Registra naves estelares, enlista pilotos, gestiona asignaciones y mantiene un log de auditoría inmutable de cada operación. Construido con arquitectura hexagonal pura, separación estricta de capas y cobertura de tests en todos los niveles.

---

## Por qué existe este proyecto

La mayoría de los sistemas de gestión que se ven en portfolios son CRUDs directos: controller → repository, sin ninguna separación entre la lógica de negocio y la infraestructura. Ese enfoque funciona para demos, pero no refleja cómo se construyen sistemas reales que crecen, cambian de base de datos, se testean seriamente o se mantienen por equipos.

Este proyecto existe para demostrar lo contrario:

- **El dominio no sabe que Spring existe.** Las clases `Starship`, `Pilot` y `AssignPilotDomainService` son Java puro. No hay una sola anotación de framework en la capa de dominio.
- **Las reglas de negocio viven donde corresponde.** BR-01 (un CADET no puede pilotar un DESTROYER) está modelada en `AssignPilotDomainService`, no en un `if` dentro de un controller.
- **El audit log es estructuralmente inmutable.** No hay `UPDATE` ni `DELETE` sobre esa tabla. La base de datos lo garantiza.
- **Los tests cubren cada capa de forma independiente.** 82 tests: unitarios para dominio, de integración para persistencia, de slice para controllers, y end-to-end para los flujos completos.

---

## Stack tecnológico

### Backend

| Capa | Tecnología | Versión |
|---|---|---|
| Lenguaje | Java | 21 |
| Framework | Spring Boot | 3.4.1 |
| Persistencia | Spring Data JPA + Hibernate | — |
| Base de datos | PostgreSQL | 16 |
| Migraciones | Flyway | — |
| Generación de IDs | java-uuid-generator (UUID v7) | 5.1.0 |
| Contenedor | Docker + Docker Compose | — |
| Build | Maven | 3.9+ |

### Frontend

| Capa | Tecnología | Versión |
|---|---|---|
| Framework | React | 19 |
| Lenguaje | TypeScript | 5 |
| Build tool | Vite | 8 |
| Estilos | Tailwind CSS | 4 |
| Animaciones | Framer Motion | 12 |
| Routing | React Router | 7 |
| Server state | TanStack Query | 5 |
| HTTP client | Axios | 1.14 |

### Testing

| Tipo | Herramienta |
|---|---|
| Unit tests | JUnit 5 + Mockito |
| Controller tests | MockMvc |
| Integración BD | Testcontainers + PostgreSQL |
| Integration tests | @SpringBootTest + TestRestTemplate |

---

## Arquitectura

El sistema sigue **Arquitectura Hexagonal (Ports & Adapters)**, también conocida como Arquitectura Limpia. La regla central es simple: las dependencias solo apuntan hacia adentro. El dominio no conoce a nadie. La infraestructura conoce al dominio, pero no al revés.

```
┌─────────────────────────────────────────────────────────────┐
│                        INFRASTRUCTURE                        │
│                                                              │
│   ┌─────────────┐    ┌─────────────────────────────────┐    │
│   │  REST API   │    │         Persistence              │    │
│   │             │    │   (JPA + Flyway + PostgreSQL)    │    │
│   │ Controllers │    │   StarshipPersistenceAdapter     │    │
│   │    DTOs     │    │   PilotPersistenceAdapter        │    │
│   │  Mappers    │    │   AuditLogPersistenceAdapter     │    │
│   └──────┬──────┘    └──────────────┬──────────────────┘    │
│          │                          │                        │
│          ▼                          ▼                        │
│   ┌─────────────────────────────────────────────────────┐   │
│   │                   APPLICATION                        │   │
│   │                                                      │   │
│   │   CreateStarshipUseCase     GetStarshipUseCase       │   │
│   │   CreatePilotUseCase        AssignPilotUseCase       │   │
│   │   UpdateStarshipStatusUseCase  UnassignPilotUseCase  │   │
│   │                                                      │   │
│   └──────────────────────┬──────────────────────────────┘   │
│                           │                                  │
│                           ▼                                  │
│   ┌─────────────────────────────────────────────────────┐   │
│   │                     DOMAIN                           │   │
│   │                                                      │   │
│   │   Starship   Pilot   AuditEvent                      │   │
│   │   ShipClass  PilotRank  StarshipStatus               │   │
│   │   AssignPilotDomainService  (BR-01)                  │   │
│   │                                                      │   │
│   │   <<interfaces>>                                     │   │
│   │   StarshipRepository  PilotRepository  AuditLogPort  │   │
│   └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### Flujo de una operación

```
POST /api/v1/pilots/{id}/assign
        │
        ▼
PilotController                 ← HTTP boundary, transforma request a Command
        │
        ▼
AssignPilotToStarshipUseCase    ← orquesta: carga entidades, llama servicio de dominio
        │
        ├──▶ PilotRepository.findById()          ← Port (interfaz del dominio)
        ├──▶ StarshipRepository.findById()        ← Port
        ├──▶ AssignPilotDomainService.validate()  ← BR-01: CADET + DESTROYER → 422
        ├──▶ pilot.assignToStarship(starshipId)   ← Mutación en el aggregate root
        ├──▶ PilotRepository.save(pilot)          ← Port
        └──▶ AuditLogPort.record(event)           ← Puerto de auditoría
                │
                ▼
        PilotPersistenceAdapter  ← Implementa el port con JPA
        AuditLogPersistenceAdapter ← Implementa el port, persiste JSONB
```

---

## Modelo de dominio

### Entidades

**Starship** — Aggregate root. Tiene un `shipClass` inmutable y un `status` mutable. La única operación de escritura sobre el status es decommission.

**Pilot** — Aggregate root. Tiene un `rank` inmutable y un `starshipId` nullable. Null significa no asignado.

### Value Objects

```
ShipClass:     DESTROYER | CRUISER | FIGHTER
PilotRank:     SITH(3) | OFFICER(2) | CADET(1)
StarshipStatus: ACTIVE | DECOMMISSIONED
```

`PilotRank` lleva un nivel de autorización numérico. `ShipClass.DESTROYER` requiere nivel >= 2. Esta lógica vive en `AssignPilotDomainService`, no en los enums.

### Reglas de negocio

| ID | Regla | Implementación | HTTP |
|---|---|---|---|
| BR-01 | CADET no puede ser asignado a una nave DESTROYER | `AssignPilotDomainService` | 422 |
| BR-02 | Un piloto ya asignado no puede ser reasignado sin desasignar primero | `AssignPilotToStarshipUseCase` | 409 |
| BR-03 | No se puede desasignar un piloto que no tiene asignación | `UnassignPilotFromStarshipUseCase` | 409 |
| BR-04 | Una nave DECOMMISSIONED no acepta asignaciones | `AssignPilotToStarshipUseCase` | 409 |

### Audit Log

El log de auditoría es estructuralmente inmutable. No hay `@PreUpdate`, no hay `updated_at`, y no hay operaciones de UPDATE o DELETE sobre la tabla. Cada evento es un registro nuevo con payload JSONB flexible.

```sql
CREATE TABLE audit_log (
    id          UUID        NOT NULL PRIMARY KEY,
    event_type  VARCHAR(64) NOT NULL,
    entity_type VARCHAR(64) NOT NULL,
    entity_id   UUID        NOT NULL,
    actor       VARCHAR(128),
    payload     JSONB,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
    -- Sin updated_at. Intencional.
);
```

---

## Esquema de base de datos

```
starships
├── id           UUID PK
├── name         VARCHAR(255)
├── model        VARCHAR(255)
├── ship_class   VARCHAR(50)
├── status       VARCHAR(50) DEFAULT 'ACTIVE'
├── created_at   TIMESTAMPTZ
└── updated_at   TIMESTAMPTZ

pilots
├── id           UUID PK
├── name         VARCHAR(255)
├── rank         VARCHAR(50)
├── starship_id  UUID FK → starships(id) NULLABLE
├── created_at   TIMESTAMPTZ
└── updated_at   TIMESTAMPTZ

audit_log (append-only)
├── id           UUID PK
├── event_type   VARCHAR(64)
├── entity_type  VARCHAR(64)
├── entity_id    UUID
├── actor        VARCHAR(128)
├── payload      JSONB
└── occurred_at  TIMESTAMPTZ
```

Los IDs son **UUID v7** (time-ordered). A diferencia de UUID v4, los UUID v7 son monotónicamente crecientes, lo que mejora el rendimiento de los índices B-tree en PostgreSQL al reducir page splits y fragmentación.

---

## API REST

### Starships

```
POST   /api/v1/starships                    → 201  Registrar nave
GET    /api/v1/starships                    → 200  Listar todas
GET    /api/v1/starships/{id}               → 200  Obtener por ID
POST   /api/v1/starships/{id}/decommission  → 200  Descomisionar
```

### Pilots

```
POST   /api/v1/pilots                       → 201  Enlistar piloto
GET    /api/v1/pilots                       → 200  Listar todos
GET    /api/v1/pilots/{id}                  → 200  Obtener por ID
POST   /api/v1/pilots/{id}/assign           → 200  Asignar a nave
POST   /api/v1/pilots/{id}/unassign         → 200  Desasignar
```

### Códigos de error

| Código | Significado |
|---|---|
| 400 | Datos inválidos en el request |
| 404 | Nave o piloto no encontrado |
| 409 | Conflicto de estado (ya asignado, no asignado, nave decommissioned) |
| 422 | Violación de regla de negocio (BR-01: rango insuficiente) |
| 500 | Error interno no manejado |

---

## Tests

```
82 tests — 0 fallos

Unit tests (dominio)
├── PilotTest              (7)   — comportamiento del aggregate root
├── StarshipTest           (5)   — comportamiento del aggregate root
└── AssignPilotDomainServiceTest (7) — validación BR-01

Unit tests (application)
├── CreateStarshipUseCaseTest    (5)
├── CreatePilotUseCaseTest       (5)
├── GetStarshipUseCaseTest       (3)
├── GetPilotUseCaseTest          (3)
├── ListStarshipsUseCaseTest     (2)
├── ListPilotsUseCaseTest        (2)
├── UpdateStarshipStatusUseCaseTest (4)
├── AssignPilotToStarshipUseCaseTest (5)
└── UnassignPilotFromStarshipUseCaseTest (4)

Integration tests (persistencia — PostgreSQL real)
├── StarshipPersistenceAdapterTest (4)
├── PilotPersistenceAdapterTest    (4)
└── AuditLogPersistenceAdapterTest (4)

Controller tests (MockMvc)
├── StarshipControllerTest (6)
└── PilotControllerTest    (7)

End-to-end integration
└── FleetIntegrationTest   (4)   — flujos completos sobre HTTP
```

Los tests de persistencia corren contra PostgreSQL real (no H2, no mocks). Se usa `@DataJpaTest` con `@AutoConfigureTestDatabase(replace = NONE)` apuntando a la misma instancia Docker que desarrollo, con el perfil `test`.

Los tests end-to-end levantan el contexto completo con `@SpringBootTest(webEnvironment = RANDOM_PORT)` y hacen HTTP real con `TestRestTemplate`.

---

## Cómo correrlo

### Requisitos

- Java 21
- Maven 3.9+
- Docker Desktop
- Node.js 18+

### Backend

```bash
# 1. Levantar PostgreSQL
docker compose up -d

# 2. Correr la aplicación
JAVA_HOME=/path/to/java21 mvn spring-boot:run

# La API queda disponible en http://localhost:8080
```

### Frontend

```bash
cd frontend
npm install
npm run dev

# Disponible en http://localhost:5173
# Proxy configurado hacia http://localhost:8080
```

### Tests

```bash
# Suite completa
JAVA_HOME=/path/to/java21 mvn test

# Solo integración
JAVA_HOME=/path/to/java21 mvn test -Dtest="**/integration/**"
```

### Seed de datos

```bash
cd frontend
node seed.mjs
```

Inserta 20 naves y 22 pilotos canónicos de la saga (Executor, Millennium Falcon, Darth Vader, Luke Skywalker, etc.).

---

## Estructura del proyecto

```
gentle/
├── src/main/java/com/imperialfleet/auditor/
│   ├── domain/
│   │   ├── model/          Starship.java, Pilot.java
│   │   ├── valueobject/    ShipClass, PilotRank, StarshipStatus
│   │   ├── exception/      Excepciones de dominio (8)
│   │   ├── port/           StarshipRepository, PilotRepository, AuditLogPort
│   │   └── service/        AssignPilotDomainService
│   ├── application/
│   │   ├── command/        Commands (5 records)
│   │   └── usecase/        Use cases (9 clases)
│   └── infrastructure/
│       ├── config/         UseCaseConfig, InfrastructureConfig
│       ├── web/            Controllers, DTOs, GlobalExceptionHandler
│       └── persistence/    Adapters, JPA entities, Mappers, Flyway migrations
├── src/test/               82 tests organizados por capa
├── frontend/               React + TypeScript SPA
└── docker-compose.yml      PostgreSQL 16
```

---

## Decisiones técnicas relevantes

**UUID v7 en lugar de UUID v4**
Los UUID v4 son completamente aleatorios. Cuando se usan como primary key en PostgreSQL, cada INSERT puede caer en cualquier página del índice B-tree, causando fragmentación. Los UUID v7 son time-ordered: los inserts recientes van al final del índice, igual que un SERIAL, pero sin los problemas de coordinación en sistemas distribuidos.

**Upsert en adapters, no en el dominio**
El método `save()` de los adapters de persistencia hace `findById().orElseGet(() -> toJpaEntity())` antes del save. Esto evita que `@PrePersist` (que solo corre en INSERT) pierda el `created_at` cuando JPA llama a `merge()` sobre una entidad existente. El dominio no sabe nada de esto.

**Sin `@Service` en los use cases**
Los use cases son clases Java puras sin anotaciones de Spring. Se registran como beans en `UseCaseConfig` con `@Bean` factory methods. Esto mantiene la capa de aplicación libre de dependencias de framework, igual que el dominio.

**JSONB para el payload del audit log**
Los eventos de auditoría tienen datos variables según el tipo de evento. Usar una columna JSONB permite agregar nuevos tipos de eventos sin alterar el schema. PostgreSQL indexa JSONB de forma eficiente con GIN indexes si se necesita búsqueda por contenido.

**`@MockitoBean` sobre `@MockBean`**
En los tests de controller con `@WebMvcTest`, se usa `@MockitoBean` (Spring Boot 3.4+) en lugar del deprecated `@MockBean`. Diferencia: `@MockitoBean` integra con Mockito 5 y no genera warnings de deprecación.
