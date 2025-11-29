-- V2__seed_calendly_config.sql
-- Seed Calendly integration config

INSERT INTO api_providers (name, base_url, auth_type, description, active)
VALUES ('Calendly', 'https://api.calendly.com', 'BEARER_TOKEN', 
        'Calendly scheduling platform integration', TRUE);

-- Add users endpoint
INSERT INTO api_endpoints (provider_id, name, endpoint_path, http_method, description, 
                          request_config, pagination_config, active)
VALUES (
    (SELECT id FROM api_providers WHERE name = 'Calendly'),
    'list_users',
    '/users',
    'GET',
    'Retrieve list of users from Calendly organization',
    '{"queryParams": ["organization"], "headers": {"Content-Type": "application/json"}}',
    '{"type": "cursor", "pageTokenParam": "page_token", "countParam": "count", "defaultPageSize": 100, "responsePageTokenPath": "pagination.next_page_token", "responseCollectionPath": "collection"}',
    TRUE
);

-- Field mappings for Calendly users
INSERT INTO field_mappings (endpoint_id, source_field, target_field, data_type, required)
VALUES 
    ((SELECT id FROM api_endpoints WHERE name = 'list_users' AND provider_id = 
        (SELECT id FROM api_providers WHERE name = 'Calendly')),
     'uri', 'externalId', 'STRING', TRUE),
    
    ((SELECT id FROM api_endpoints WHERE name = 'list_users' AND provider_id = 
        (SELECT id FROM api_providers WHERE name = 'Calendly')),
     'name', 'name', 'STRING', FALSE),
    
    ((SELECT id FROM api_endpoints WHERE name = 'list_users' AND provider_id = 
        (SELECT id FROM api_providers WHERE name = 'Calendly')),
     'email', 'email', 'STRING', FALSE),
    
    ((SELECT id FROM api_endpoints WHERE name = 'list_users' AND provider_id = 
        (SELECT id FROM api_providers WHERE name = 'Calendly')),
     'created_at', 'createdAt', 'DATETIME', FALSE),
    
    ((SELECT id FROM api_endpoints WHERE name = 'list_users' AND provider_id = 
        (SELECT id FROM api_providers WHERE name = 'Calendly')),
     'updated_at', 'updatedAt', 'DATETIME', FALSE);

-- Note: Add real credentials via API, not in SQL!
-- Example (don't commit real tokens):
-- INSERT INTO api_credentials (provider_id, environment, auth_data_encrypted, active)
-- VALUES ((SELECT id FROM api_providers WHERE name = 'Calendly'),
--         'SANDBOX', 'ENCRYPTED_TOKEN', TRUE);
