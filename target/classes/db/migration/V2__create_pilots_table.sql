-- V2: Create pilots table
-- starship_id is nullable — null means pilot is unassigned

CREATE TABLE pilots
(
    id          UUID         NOT NULL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    rank        VARCHAR(50)  NOT NULL,
    starship_id UUID         REFERENCES starships (id),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_pilots_starship_id ON pilots (starship_id);
CREATE INDEX idx_pilots_rank ON pilots (rank);
