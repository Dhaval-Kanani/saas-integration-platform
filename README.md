# CloudEagle Integration Builder

Spring Boot app that integrates with SaaS platforms like Calendly, Dropbox, etc. Everything's database-driven, so adding new integrations doesn't require code changes.

## Features
- One generic client for all external APIs
- Database-driven config
- Field mapping to transform data
- Handles pagination (cursor and offset)
- Multiple auth types (Bearer, API key, OAuth2, Basic)
- Retry with exponential backoff
- Logs all API calls
- Calendly example included

## How it Works

**Database tables:**
- api_providers - App details
- api_endpoints - URL paths and pagination
- field_mappings - Data transformation rules
- api_credentials - Encrypted tokens
- fetched_users - Synced user data
- api_call_logs - Audit trail

**Main classes:**
- GenericApiClient - One method calls all APIs
- ConfigurationService - Loads configs
- FieldMappingService - Transforms data
- CalendlyIntegrationService - Example

## Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 14+ (or use H2 for testing)

## Quick Start

For testing with H2 (no database needed):
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

For PostgreSQL:
1. Create database: `CREATE DATABASE cloudeagle_integration;`
2. Update `application.yml` with your credentials
3. Run: `mvn spring-boot:run`

Flyway creates tables and loads Calendly config automatically.

## Endpoints

```
GET  /api/configuration/health - Check if running
POST /api/configuration/credentials - Save API token
POST /api/integrations/calendly/sync - Sync users
GET  /api/integrations/calendly/users - Get synced users
GET  /api/integrations/calendly/count - User count
```

## Example

```bash
# Save token
curl -X POST http://localhost:8080/api/configuration/credentials \
  -d "providerName=Calendly" -d "authToken=YOUR_TOKEN" -d "environment=SANDBOX"

# Sync users
curl -X POST http://localhost:8080/api/integrations/calendly/sync \
  -d "organizationUri=https://api.calendly.com/organizations/YOUR_ORG" \
  -d "environment=SANDBOX"

# View users
curl http://localhost:8080/api/integrations/calendly/users
```

## Adding New Integrations

To add a new SaaS app (e.g., Dropbox), just add config to the database:

### 1. Add Provider
```sql
INSERT INTO api_providers (name, base_url, auth_type, description, active)
VALUES ('Dropbox', 'https://api.dropboxapi.com', 'BEARER_TOKEN', 
        'Dropbox file storage', TRUE);
```

### 2. Add Endpoint
```sql
INSERT INTO api_endpoints (provider_id, name, endpoint_path, http_method, 
                          pagination_config, active)
VALUES (
    (SELECT id FROM api_providers WHERE name = 'Dropbox'),
    'list_users',
    '/2/team/members/list_v2',
    'POST',
    '{"type": "cursor", "pageTokenParam": "cursor"}'::jsonb,
    TRUE
);
```

### 3. Add Field Mappings
```sql
INSERT INTO field_mappings (endpoint_id, source_field, target_field, data_type)
VALUES 
    ((SELECT id FROM api_endpoints WHERE name = 'list_users' 
      AND provider_id = (SELECT id FROM api_providers WHERE name = 'Dropbox')),
     'profile.account_id', 'externalId', 'STRING'),
    ((SELECT id FROM api_endpoints WHERE name = 'list_users' 
      AND provider_id = (SELECT id FROM api_providers WHERE name = 'Dropbox')),
     'profile.email', 'email', 'STRING');
```

### 4. Use It
```java
@Service
public class DropboxIntegrationService {
    private final GenericApiClient apiClient;
    private final ConfigurationService configService;
    
    public void fetchUsers() {
        ApiProvider provider = configService.getProvider("Dropbox");
        ApiEndpoint endpoint = configService.getEndpoint("Dropbox", "list_users");
        // use generic API client - same as Calendly
    }
}
```

## Project Structure
```
src/main/java/com/cloudeagle/integration/
├── IntegrationBuilderApplication.java
├── controller/
│   ├── CalendlyIntegrationController.java
│   └── ConfigurationController.java
├── service/
│   ├── GenericApiClient.java
│   ├── ConfigurationService.java
│   ├── FieldMappingService.java
│   └── CalendlyIntegrationService.java
├── repository/
│   ├── ApiProviderRepository.java
│   ├── ApiEndpointRepository.java
│   ├── FieldMappingRepository.java
│   ├── ApiCredentialRepository.java
│   ├── FetchedUserRepository.java
│   └── ApiCallLogRepository.java
├── model/
│   ├── entity/
│   │   ├── ApiProvider.java
│   │   ├── ApiEndpoint.java
│   │   ├── FieldMapping.java
│   │   ├── ApiCredential.java
│   │   ├── FetchedUser.java
│   │   └── ApiCallLog.java
│   └── dto/
│       ├── ApiCallRequest.java
│       ├── ApiCallResponse.java
│       └── UserDataDto.java
├── util/
│   ├── EncryptionUtils.java
│   └── JsonUtils.java
└── exception/
    └── GlobalExceptionHandler.java

src/main/resources/
├── application.yml
└── db/migration/
    ├── V1__initial_schema.sql
    └── V2__seed_calendly_config.sql
```

## Design

Database-driven approach means you can add new SaaS apps by just inserting config rows - no code changes or redeployment needed.

Generic API client keeps things consistent - same error handling, logging, and retry logic for all integrations.

## Security
- Credentials encrypted (Jasypt)
- Sandbox/production separation
- All API calls logged
- Input validation

## Testing
H2 console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:testdb`, user: `sa`)

## TODO
- More integrations (Dropbox, Slack)
- UI for managing integrations
- Webhooks
- Rate limiting
