# Skill Registry — imperial-fleet-auditor

Generated: 2026-03-31
Project: imperial-fleet-auditor
Stack: Java 21, Spring Boot 3.4+, Maven, Hexagonal Architecture

---

## User Skills

| Skill | Trigger Context |
|-------|----------------|
| `judgment-day` | Code review, adversarial validation, quality gate before PR |
| `branch-pr` | Creating pull requests, preparing changes for review |
| `issue-creation` | Creating GitHub issues, reporting bugs, requesting features |
| `skill-creator` | Creating new AI skills or documenting patterns for AI |

## SDD Skills (auto-managed by orchestrator)

| Skill | Phase |
|-------|-------|
| `sdd-init` | Initialization |
| `sdd-explore` | Exploration |
| `sdd-propose` | Proposal |
| `sdd-spec` | Specifications |
| `sdd-design` | Technical design |
| `sdd-tasks` | Task breakdown |
| `sdd-apply` | Implementation |
| `sdd-verify` | Verification |
| `sdd-archive` | Archive |

## Compact Rules

### judgment-day
- Run two independent blind judge sub-agents in parallel before any PR
- Each judge reviews independently, no cross-contamination
- Synthesize findings, apply fixes, re-judge until both pass or escalate after 2 iterations

### branch-pr
- Follow issue-first enforcement: every PR must reference a GitHub issue
- PR title: conventional commit format (feat/fix/refactor/chore)
- Body: Summary bullets + test plan checklist

### issue-creation
- Issue title: short, imperative (e.g. "Add Starship domain entity")
- Labels: bug / feature / chore / tech-debt
- Include acceptance criteria in the body

## Project Conventions

### Architecture
- Hexagonal Architecture (Ports & Adapters)
- Layers: `domain/` → `application/` → `infrastructure/`
- No framework imports in `domain/` layer
- All entity IDs must be UUID v7

### Java/Spring Boot
- Java 21, Spring Boot 3.4+, Maven
- UUIDs generated server-side, never client-side
- Enums as Value Objects for constrained domains (e.g. Rank, ShipClass)
- Audit log for every state-changing operation

### Testing (Strict TDD Mode ENABLED)
- Write test FIRST, then implementation
- Unit tests: JUnit 5 + Mockito (domain and application layers)
- Integration tests: @SpringBootTest + Testcontainers (PostgreSQL)
- No test skips without explicit justification
