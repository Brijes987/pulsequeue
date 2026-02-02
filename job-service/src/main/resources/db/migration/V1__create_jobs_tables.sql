CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE jobs (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4()::text,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    payload JSONB,
    cron_expression VARCHAR(100),
    scheduled_at TIMESTAMP,
    current_retry_count INTEGER DEFAULT 0,
    user_id VARCHAR(36) NOT NULL,
    timeout_seconds INTEGER,
    error_message VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_user_id ON jobs(user_id);
CREATE INDEX idx_status ON jobs(status);
CREATE INDEX idx_type ON jobs(type);
CREATE INDEX idx_scheduled_at ON jobs(scheduled_at);

CREATE TABLE retry_policies (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4()::text,
    job_id VARCHAR(36) NOT NULL UNIQUE,
    max_retries INTEGER NOT NULL DEFAULT 3,
    initial_delay_seconds INTEGER NOT NULL DEFAULT 1,
    backoff_multiplier DOUBLE PRECISION NOT NULL DEFAULT 2.0,
    max_delay_seconds INTEGER NOT NULL DEFAULT 300,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

CREATE TABLE job_executions (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4()::text,
    job_id VARCHAR(36) NOT NULL,
    attempt_number INTEGER NOT NULL,
    success BOOLEAN NOT NULL,
    error_message VARCHAR(2000),
    stack_trace TEXT,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    duration_ms BIGINT,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

CREATE INDEX idx_job_id ON job_executions(job_id);
CREATE INDEX idx_started_at ON job_executions(started_at);

CREATE TABLE dead_letter_jobs (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4()::text,
    original_job_id VARCHAR(36) NOT NULL,
    job_name VARCHAR(100) NOT NULL,
    payload JSONB,
    failure_reason VARCHAR(2000) NOT NULL,
    stack_trace TEXT,
    total_attempts INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_original_job_id ON dead_letter_jobs(original_job_id);
CREATE INDEX idx_created_at ON dead_letter_jobs(created_at);
