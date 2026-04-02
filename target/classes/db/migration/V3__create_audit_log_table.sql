-- V3: Create audit_log table
-- APPEND-ONLY: no UPDATE or DELETE operations are ever performed on this table.
-- No updated_at column — audit records are immutable by design.
-- payload is JSONB for flexible event-specific data without schema migrations.

CREATE TABLE audit_log
(
    id          UUID        NOT NULL PRIMARY KEY,
    event_type  VARCHAR(64) NOT NULL,
    entity_type VARCHAR(64) NOT NULL,
    entity_id   UUID        NOT NULL,
    actor       VARCHAR(128),
    payload     JSONB,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Performance indexes for audit queries
CREATE INDEX idx_audit_log_entity   ON audit_log (entity_id, occurred_at DESC);
CREATE INDEX idx_audit_log_event    ON audit_log (event_type, occurred_at DESC);
CREATE INDEX idx_audit_log_occurred ON audit_log (occurred_at DESC);
