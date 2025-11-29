-- V1__initial_schema.sql
-- Create API Providers table
CREATE TABLE api_providers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    base_url VARCHAR(500) NOT NULL,
    auth_type VARCHAR(50) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create API Endpoints table
CREATE TABLE api_endpoints (
    id BIGSERIAL PRIMARY KEY,
    provider_id BIGINT NOT NULL REFERENCES api_providers(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    endpoint_path VARCHAR(500) NOT NULL,
    http_method VARCHAR(10) NOT NULL,
    description TEXT,
    request_config TEXT,
    pagination_config TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create Field Mappings table
CREATE TABLE field_mappings (
    id BIGSERIAL PRIMARY KEY,
    endpoint_id BIGINT NOT NULL REFERENCES api_endpoints(id) ON DELETE CASCADE,
    source_field VARCHAR(255) NOT NULL,
    target_field VARCHAR(255) NOT NULL,
    data_type VARCHAR(50),
    transformation_rule TEXT,
    required BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create API Credentials table
CREATE TABLE api_credentials (
    id BIGSERIAL PRIMARY KEY,
    provider_id BIGINT NOT NULL REFERENCES api_providers(id) ON DELETE CASCADE,
    environment VARCHAR(50) NOT NULL,
    auth_data_encrypted TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create Fetched Users table
CREATE TABLE fetched_users (
    id BIGSERIAL PRIMARY KEY,
    provider_id BIGINT NOT NULL REFERENCES api_providers(id) ON DELETE CASCADE,
    external_id VARCHAR(255) NOT NULL,
    name VARCHAR(500),
    email VARCHAR(500),
    user_data TEXT,
    fetched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    unique_key VARCHAR(500) UNIQUE
);

CREATE INDEX idx_provider_external_id ON fetched_users(provider_id, external_id);
CREATE INDEX idx_fetched_at ON fetched_users(fetched_at);

-- Create API Call Logs table
CREATE TABLE api_call_logs (
    id BIGSERIAL PRIMARY KEY,
    endpoint_id BIGINT NOT NULL REFERENCES api_endpoints(id) ON DELETE CASCADE,
    request_url VARCHAR(1000),
    request_headers TEXT,
    request_body TEXT,
    response_status INTEGER,
    response_body TEXT,
    status VARCHAR(50) NOT NULL,
    error_message TEXT,
    duration_ms BIGINT,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_endpoint_timestamp ON api_call_logs(endpoint_id, timestamp);
CREATE INDEX idx_status_timestamp ON api_call_logs(status, timestamp);
