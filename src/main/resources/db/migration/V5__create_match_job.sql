CREATE TABLE match_job (
    id           VARCHAR(36) PRIMARY KEY,
    status       VARCHAR(20) NOT NULL,
    result_json  TEXT,
    created_at   TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ
);
