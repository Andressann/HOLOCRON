-- V1: Create starships table
-- Note: 'class' is a SQL reserved word — column is named 'class' as per design,
-- mapped in JPA with @Column(name = "class")

CREATE TABLE starships
(
    id         UUID         NOT NULL PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    model      VARCHAR(255) NOT NULL,
    class      VARCHAR(50)  NOT NULL,
    status     VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_starships_status ON starships (status);
