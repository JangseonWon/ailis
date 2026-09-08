# EX Gateway Service

External API Gateway for AILIS (Laboratory Information System).

## Overview

EX Gateway serves as the API Gateway for external client integrations in the AILIS system. It handles authentication, authorization, and routing for external hospital/client API requests.

## Technology Stack

- **Framework**: Spring Cloud Gateway with WebFlux
- **Language**: Kotlin with JDK 21
- **Reactive**: Kotlin Coroutines + Project Reactor
- **Security**: Spring Security for auth/authz
- **Configuration**: Spring Cloud Config integration
- **Messaging**: Apache Kafka
- **Caching**: Redis

## Architecture

This service follows Clean Architecture (Hexagonal Architecture) principles:

```
src/main/kotlin/com/idrsys/ailis/exgateway/
├── adapter/              # External interface adapters
│   ├── external/         # External service clients
│   ├── repository/       # Repository implementations
│   └── web/              # Gateway filters and routes
├── application/          # Use cases and application services
│   ├── dto/              # Application DTOs
│   ├── service/          # Application service implementations
│   └── usecase/          # Use case interfaces
├── domain/               # Business entities and core logic
│   ├── model/            # Domain models
│   ├── repository/       # Repository interfaces
│   └── enums/            # Domain enums
└── infrastructure/       # Infrastructure configurations
    ├── config/           # Spring configuration
    ├── entity/           # Persistence entities
    ├── security/         # Security configuration
    └── persistence/      # Data access configuration
```

## Configuration

Configuration is managed via Spring Cloud Config Server. The service looks for configuration at:
- Config Server: `http://localhost:8888` (configurable via `CONFIG_SERVER_URL`)
- Profile: `local` (default for development)

## Running the Service

### Prerequisites
- JDK 21
- Running Config Server
- Redis (for caching)
- Kafka (for messaging)

### Commands

```bash
# Build
./gradlew build

# Run tests
./gradlew test

# Run locally
./gradlew bootRun

# Run with specific profile
./gradlew bootRun --args='--spring.profiles.active=local'
```

## Port

- Default port: **8100**

## Health Check

```bash
curl http://localhost:8100/actuator/health
```
