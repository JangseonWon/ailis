# FO-BASE Service

Front Office Base Service for AILIS Laboratory Information System.

## Overview

This service handles base/foundation operations for the Front Office interface, including system codes, reference data, roles, permissions, and common functionalities shared across FO modules.

## Technical Stack

- **Spring Boot**: 3.5.5
- **Java Version**: 21
- **Language**: Kotlin 1.9.25
- **Database**: PostgreSQL (with JPA)
- **Configuration**: Spring Cloud Config
- **Logging**: Log4j2 + kotlin-logging-jvm
- **Architecture**: Hexagonal/Clean Architecture

## Port

- **8201**

## Dependencies

### Core
- Spring Web (MVC)
- Spring Data JPA
- Spring Boot Actuator
- Spring Cloud Config Client

### Database
- PostgreSQL Driver
- H2 (for testing)

### Security
- JWT (jjwt)

### Custom Libraries
- data-lib:3.2.6.3-idr (IDRSYS Data Library)

### Logging
- Log4j2
- kotlin-logging-jvm:7.0.0

## Project Structure

```
src/main/kotlin/com/vibesketch/fobase/
├── adapter/              # Adapter Layer (외부 시스템 연동)
│   ├── external/         # 외부 API 클라이언트
│   ├── repository/       # Repository 구현체
│   │   └── impl/
│   └── web/              # REST Controllers
│       └── dto/          # Request/Response DTOs
├── application/          # Application Layer (비즈니스 로직 조율)
│   ├── dto/              # Service DTOs
│   ├── service/          # Application Services
│   └── usecase/          # Use Cases
├── domain/               # Domain Layer (핵심 비즈니스 로직)
│   ├── model/            # Domain Models
│   ├── repository/       # Repository Interfaces
│   └── enums/            # Domain Enums
└── infrastructure/       # Infrastructure Layer (기술적 세부사항)
    ├── config/           # Configuration Classes
    ├── entity/           # JPA Entities
    ├── security/         # Security Configuration
    └── persistence/      # Persistence Configuration
```

## How to Run

### Prerequisites
- Java 21 installed
- Config Server running on http://localhost:8888
- PostgreSQL database configured via Config Server

### Run Locally

```bash
./gradlew bootRun
```

### Build

```bash
./gradlew build
```

### Test

```bash
./gradlew test
```

## Configuration

All operational configurations (database, server port, thread settings, etc.) are managed through Spring Cloud Config Server.

Local `application.yml` only contains:
- Application name
- Config Server connection settings

## Next Steps

1. Configure service settings in Config Server (`app-config/fo-base-service-local.yml`)
2. Implement domain models in `domain/model/`
3. Define repository interfaces in `domain/repository/`
4. Create JPA entities in `infrastructure/entity/`
5. Implement repositories in `adapter/repository/impl/`
6. Build use cases in `application/usecase/`
7. Create REST controllers in `adapter/web/`
8. Write tests following TDD approach

## Development Guidelines

- Follow Clean Architecture principles
- Use TDD for domain logic
- Keep layers properly separated
- Use JWT for authentication/authorization in CUD operations
- Apply proper logging with kotlin-logging-jvm
- Ensure all tests pass before committing

## Related Services

- **Config Service**: Configuration management
- **API Gateway**: Request routing and authentication
- **BASE Service**: Backend base service integration
