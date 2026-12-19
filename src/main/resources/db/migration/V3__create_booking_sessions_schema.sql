ALTER TABLE bookings
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE booking_sessions (
    id                UUID                     PRIMARY KEY,
    session_type      VARCHAR(20)              NOT NULL,
    status            VARCHAR(20)              NOT NULL,
    target_pnr        VARCHAR(6),
    base_version      BIGINT,
    working_state     JSONB                    NOT NULL,
    currency          VARCHAR(3)               NOT NULL,
    original_total    NUMERIC(12, 2)           NOT NULL,
    working_total     NUMERIC(12, 2)           NOT NULL,
    adjustment_amount NUMERIC(12, 2)           NOT NULL,
    expires_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_booking_sessions_target_pnr ON booking_sessions (target_pnr);
