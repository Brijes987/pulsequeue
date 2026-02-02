CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE scheduled_jobs (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4()::text,
    job_id VARCHAR(36) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    payload JSONB,
    cron_expression VARCHAR(100),
    next_run_at TIMESTAMP NOT NULL,
    last_run_at TIMESTAMP,
    user_id VARCHAR(36) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_next_run_at ON scheduled_jobs(next_run_at);
CREATE INDEX idx_status ON scheduled_jobs(status);
