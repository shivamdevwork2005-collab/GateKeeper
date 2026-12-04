<div align="center">

# GateKeeper

### B2B API Management & Smart Gateway Platform

**A centralized control plane for managing organizations, API routes, and gateway configuration.**

[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-Management%20Database-4479A1?logo=mysql)](https://www.mysql.com/)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-Event%20Messaging-231F20?logo=apachekafka)](https://kafka.apache.org/)
[![Redis](https://img.shields.io/badge/Redis-Cache%20Infrastructure-DC382D?logo=redis)](https://redis.io/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven)](https://maven.apache.org/)

</div>

---

## Overview

**GateKeeper** is a B2B API management platform built around a multi-tenant control plane and a separately deployable smart gateway service.

It is designed to give a platform team a central place to provision customer organizations, manage tenant administrators, configure API routes, and publish configuration changes for gateway consumption.

The project is organized into three Spring Boot services:

- **API Management Service** — manages platform organizations, tenant users, API routes, route versions, and audit records.
- **Smart Gateway Service** — connects to the management service, retrieves active route configuration, and listens for configuration-change events.
- **Analytics Service** — a separate service module intended for API usage and access-event analytics. In the current source snapshot, it is at an early stage and exposes a health endpoint.

A browser-based management UI is included in the API Management Service under `src/main/resources/static`.

> **Project status:** Work in progress. This README describes the code present in this repository snapshot. Some areas, particularly analytics and the full gateway request-processing pipeline, are still under development.

## Architecture

```mermaid
flowchart TB
    User["Platform Admin / Tenant Admin"]
    UI["GateKeeper Management UI<br/>HTML · CSS · JavaScript"]

    subgraph ControlPlane["API Management Service · Port 8081"]
        Auth["Authentication<br/>JWT"]
        Org["Organization & Tenant Management"]
        Routes["API Route Management"]
        Audit["Route Versions & Audit Records"]
        DB[("MySQL<br/>gatekeeper_management")]
    end

    subgraph Messaging["Event Infrastructure"]
        Kafka[("Apache Kafka<br/>gateway-configuration-events")]
    end

    subgraph DataPlane["Smart Gateway Service · Port 8080"]
        MgmtClient["Management API Client"]
        Config["Gateway Configuration Loader"]
    end

    subgraph Analytics["Analytics Service · Port 8082"]
        AnalyticsAPI["Analytics API<br/>early-stage module"]
        Mongo[("MongoDB<br/>planned analytics storage")]
    end

    Redis[("Redis<br/>provisioned by Compose")]

    User --> UI
    UI --> Auth
    UI --> Org
    UI --> Routes
    Auth --> DB
    Org --> DB
    Routes --> DB
    Routes --> Audit
    Routes -->|"publish after DB transaction commit"| Kafka
    MgmtClient -->|"authenticate & fetch active routes"| ControlPlane
    Kafka -->|"configuration-change event"| Config
    Config --> MgmtClient
    AnalyticsAPI -.-> Mongo
    DataPlane -.-> Redis
```

### Configuration update flow

```mermaid
sequenceDiagram
    autonumber
    actor Admin as Platform / Tenant Admin
    participant UI as Management UI
    participant API as API Management Service
    participant DB as MySQL
    participant Kafka as Kafka
    participant GW as Smart Gateway Service

    Admin->>UI: Create or update an API route
    UI->>API: Authenticated REST request
    API->>API: Validate tenant and route data
    API->>DB: Persist route, version and audit record
    DB-->>API: Transaction committed
    API->>Kafka: Publish configuration-change event
    Kafka-->>GW: Deliver event
    GW->>API: Authenticate and request active routes
    API->>DB: Read active route configuration
    DB-->>API: Active routes
    API-->>GW: Route configuration response
    GW->>GW: Refresh in-memory configuration
```

## Services

### 1. API Management Service

The control plane of GateKeeper. It is responsible for platform-level and tenant-level management.

**Implemented areas visible in the current source:**

- Platform organization CRUD operations.
- Tenant administrator creation, retrieval, update, and deletion.
- Tenant organization profile retrieval and update.
- Tenant-scoped API route creation, listing, retrieval, update, status change, and deletion.
- Route configuration version history.
- Control-plane audit records.
- JWT-based login and role-based endpoint authorization.
- Request validation and centralized exception handling.
- MySQL persistence with Flyway database migrations.
- Kafka configuration-change event publishing after a successful database transaction.
- Static browser UI served by Spring Boot.

**Main API groups:**

| Area | Base path | Purpose |
|---|---|---|
| Authentication | `/api/auth` | Login and JWT issuance |
| Platform organizations | `/api/platform/organizations` | Manage customer organizations and tenant admins |
| Tenant organization | `/api/tenant/organization` | Read/update the signed-in tenant's organization |
| Tenant routes | `/api/tenant/routes` | Manage routes belonging to the current tenant |
| Route versions | `/api/tenant/route-versions/{routeId}` | Retrieve route configuration history |
| Audit records | `/api/tenant/audit-records` | Retrieve tenant audit records |
| Gateway configuration | `/api/gateway/routes` | Return active routes for the gateway service |
| Health | `/health` | Service health information |

### 2. Smart Gateway Service

A separate Spring Boot application intended to consume the configuration maintained by the control plane.

**Implemented areas visible in the current source:**

- Dedicated gateway application and configuration.
- Management API client built with Spring `RestClient`.
- Service-to-service authentication against the management service.
- Retrieval of active gateway routes.
- Kafka listener for gateway configuration-change notifications.
- Configuration refresh triggered when an event is received.
- Redis and Kafka dependencies configured in the service.

The current snapshot contains the configuration-loading and event-consumption flow. The complete production request-proxying and traffic-policy pipeline should be treated as ongoing work rather than assumed to be finished.

### 3. Analytics Service

A separately structured Spring Boot service for the analytics part of the platform.

**Current source status:**

- Independent Maven/Spring Boot service module.
- MongoDB and Kafka dependencies declared.
- Security configuration.
- Health endpoint at `/health`.

The analytics module is currently a foundation for future access-event ingestion, usage aggregation, and reporting. Those capabilities are not represented as completed features in this source snapshot.

## Management UI

The project includes a browser-based control-plane interface served from the API Management Service.

**UI areas present in the source:**

- GateKeeper sign-in screen.
- Platform/tenant-oriented navigation and role display.
- Organization directory and organization management interface.
- Route management section.
- Dashboard/overview area.
- Responsive layout and interactive feedback elements.

The UI assets are located at:

```text
api-management-service/
└── src/
    └── main/
        └── resources/
            └── static/
                ├── index.html
                ├── styles.css
                └── app.js
```

Once the API Management Service is running, open:

```text
http://localhost:8081/
```

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot 4.1.1, Spring MVC |
| Security | Spring Security, OAuth2 Resource Server support, JWT |
| Persistence | Spring Data JPA, MySQL |
| Database migrations | Flyway |
| Messaging | Apache Kafka |
| Cache / infrastructure | Redis |
| Analytics data layer | Spring Data MongoDB dependency |
| Validation | Jakarta Bean Validation |
| Frontend | HTML5, CSS3, JavaScript |
| Build | Maven |
| Local infrastructure | Docker Compose |

## Repository Structure

```text
gatekeeper/
│
├── api-management-service/
│   ├── src/main/java/
│   │   └── in/coderarmy/gatekeeper/management/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── dto/
│   │       ├── entity/
│   │       ├── event/
│   │       ├── exception/
│   │       ├── repository/
│   │       └── service/
│   ├── src/main/resources/
│   │   ├── db/migration/
│   │   └── static/
│   └── pom.xml
│
├── smart-gateway-service/
│   ├── src/main/java/
│   │   └── in/coderarmy/gatekeeper/gateway/
│   │       ├── client/
│   │       ├── config/
│   │       ├── controller/
│   │       ├── dto/
│   │       ├── event/
│   │       └── service/
│   ├── src/main/resources/
│   └── pom.xml
│
├── analytics-service/
│   ├── src/main/java/
│   │   └── in/coderarmy/gatekeeper/analytics/
│   │       ├── config/
│   │       ├── controller/
│   │       └── dto/
│   ├── src/main/resources/
│   └── pom.xml
│
└── compose.yaml
```

## Getting Started

### Prerequisites

Install the following before starting the services:

- JDK 21
- Maven (or use the included Maven Wrapper in each service)
- Docker Desktop / Docker Engine with Docker Compose
- MySQL for the API Management Service
- MongoDB if/when the analytics persistence layer is enabled

### 1. Start infrastructure

From the project root:

```bash
docker compose up -d
```

The included `compose.yaml` starts:

- Redis on `localhost:6379`
- Apache Kafka on `localhost:9092`

**Note:** The current Compose file does not start MySQL or MongoDB. Start/configure those separately if required by your local setup.

### 2. Configure the API Management Service

Create a MySQL database named:

```sql
CREATE DATABASE gatekeeper_management;
```

Configure the database connection, JWT signing secret, and Kafka connection using environment-specific configuration. Do not commit real credentials or production secrets.

Example environment variables for your local shell/deployment:

```text
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/gatekeeper_management
SPRING_DATASOURCE_USERNAME=your_mysql_username
SPRING_DATASOURCE_PASSWORD=your_mysql_password
SECURITY_JWT_SECRET=replace_with_a_long_random_secret
GATEKEEPER_KAFKA_SERVERS=localhost:9092
```

The service uses Flyway migrations from:

```text
api-management-service/src/main/resources/db/migration/
```

### 3. Run the API Management Service

From the project root:

```bash
cd api-management-service
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Default application port in the current configuration: `8081`.

### 4. Run the Smart Gateway Service

Open another terminal:

```bash
cd smart-gateway-service
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Default application port in the current configuration: `8080`.

Ensure the management API URL, gateway service credentials, and Kafka settings are configured for your environment.

### 5. Run the Analytics Service

Open another terminal:

```bash
cd analytics-service
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux:

```bash
./mvnw spring-boot:run
```

Default application port in the current configuration: `8082`.

### 6. Open the UI

Visit:

```text
http://localhost:8081/
```

Health endpoints:

```text
http://localhost:8081/health
http://localhost:8080/health
http://localhost:8082/health
```

> Local startup may require additional database, Kafka topic, and service-account setup depending on your environment. Use environment variables or an untracked local configuration file for credentials.

## Example API Requests

### Login

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "your-username",
  "password": "your-password"
}
```

The API returns a bearer token and role information. Use the token for protected management endpoints:

```http
Authorization: Bearer <access-token>
```

### Create a tenant route

```http
POST /api/tenant/routes
Authorization: Bearer <tenant-access-token>
Content-Type: application/json
```

```json
{
  "routeId": "orders-api",
  "name": "Orders API",
  "pathPattern": "/api/orders/**",
  "targetBaseUrl": "http://localhost:9001",
  "targetPathPrefix": "/orders",
  "httpMethod": "ANY"
}
```

The request body is illustrative; use the validation rules and DTO fields in the current source as the definitive contract.

## Security Notes

- Management endpoints are protected using stateless Spring Security and JWT authentication.
- Management roles include platform-admin, tenant-admin, and gateway-service access paths.
- Tenant-specific operations resolve the organization associated with the authenticated user.
- Passwords are handled through Spring's password encoder.
- Never commit database passwords, JWT secrets, service credentials, access tokens, or `.env` files.
- Replace demo/local credentials and signing secrets before any shared or production deployment.
- Review gateway endpoint authorization and production security configuration before exposing services publicly.

## Roadmap

Potential next steps as the platform evolves:

- Complete the gateway's live request-proxying pipeline.
- Apply route-level authentication, authorization, and traffic policies.
- Add rate limiting, retries, timeout policies, and idempotency where required.
- Implement analytics event ingestion and persistence.
- Build usage dashboards, API traffic metrics, and tenant-level reports.
- Add service-level integration tests and end-to-end tests.
- Add production deployment configuration, observability, and CI/CD workflows.

## Contributing

Contributions and suggestions are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Make focused changes and add/update tests.
4. Open a pull request with a clear description of the change.

## Author

**Shivam**  
GitHub: [@shivamdevwork2005-collab](https://github.com/shivamdevwork2005-collab)

---

<div align="center">

**GateKeeper — Manage APIs. Govern access. Evolve with confidence.**

</div>

