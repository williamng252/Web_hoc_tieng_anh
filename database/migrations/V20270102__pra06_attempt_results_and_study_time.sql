-- PRA-06: server-finalized result metadata and heartbeat-based active study time.
-- Run once on an existing PostgreSQL database before deploying the updated WAR.
-- New empty schemas receive these columns automatically from ListeningAttempt JPA mapping.

ALTER TABLE listening_attempts
    ADD COLUMN IF NOT EXISTS completed_at TIMESTAMPTZ NULL;

ALTER TABLE listening_attempts
    ADD COLUMN IF NOT EXISTS study_active BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE listening_attempts
    ADD COLUMN IF NOT EXISTS study_last_heartbeat_at TIMESTAMPTZ NULL;

-- Existing attempts remain incomplete until their owners finish them through PRA-06.
-- Existing study_seconds values are preserved; no historical time is fabricated.
