CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE failure_analyses (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4()::text,
    job_id VARCHAR(36) NOT NULL,
    category VARCHAR(30) NOT NULL,
    confidence DOUBLE PRECISION NOT NULL,
    analysis TEXT,
    remediation TEXT,
    analyzed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_job_id ON failure_analyses(job_id);
CREATE INDEX idx_category ON failure_analyses(category);

CREATE TABLE retry_metrics (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4()::text,
    job_id VARCHAR(36) NOT NULL,
    job_name VARCHAR(100) NOT NULL,
    attempt_number INTEGER NOT NULL,
    success BOOLEAN NOT NULL,
    delay_ms BIGINT NOT NULL,
    duration_ms BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_job_name ON retry_metrics(job_name);
CREATE INDEX idx_created_at ON retry_metrics(created_at);
