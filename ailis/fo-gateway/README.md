# FO Gateway Service

FrontOffice API Gateway for AILIS (Laboratory Information System)

## Overview

FO Gateway is the API Gateway service for FrontOffice operations in the AILIS system. It serves as the central entry point for all FrontOffice API requests from hospital clients, handling authentication, authorization, and routing to appropriate microservices.

## Technology Stack

- **Framework**: Spring Cloud Gateway with WebFlux
- **Language**: Kotlin with JDK 21
- **Reactive**: Kotlin Coroutines + Project Reactor
- **Security**: Spring Security for auth/authz
- **Configuration**: Spring Cloud Config integration
- **Caching**: Redis (Redisson)
- **Messaging**: Apache Kafka

## Architecture

This service follows Clean Architecture principles for API Gateway operations.

```
fo-gateway/src/main/kotlin/com/idrsys/ailis/fogateway/
├── adapter/                   # External interface adapters
│   ├── external/              # External service clients
│   ├── repository/            # Repository implementations
│   └── web/                   # Gateway filters and route configurations
├── application/               # Use cases and application services
│   ├── dto/                   # Application DTOs
│   ├── service/               # Application service implementations
│   └── usecase/               # Use case interfaces
├── domain/                    # Business entities and core logic
│   ├── model/                 # Domain models
│   ├── repository/            # Repository interfaces
│   └── enums/                 # Domain enums
└── infrastructure/            # Infrastructure and framework configurations
    ├── config/                # Spring configuration
    ├── entity/                # Infrastructure entities
    ├── security/              # Security configurations
    └── persistence/           # Persistence configurations
```

## Service Responsibilities

- **Authentication**: Verify user identity for FO requests
- **Authorization**: Check user permissions for requested resources
- **Routing**: Direct requests to appropriate backend services
- **Load Balancing**: Distribute traffic across service instances
- **Cross-cutting Concerns**: Logging, monitoring, error handling

## Prerequisites

- JDK 21
- Gradle 8.x
- Config Server running on port 8888
- Redis (optional, for session management)
- Kafka (optional, for event streaming)

## Configuration

The service uses Spring Cloud Config Server for configuration management.

- **Port**: 8002
- **Config Server**: http://localhost:8888

## Build & Run

```bash
# Build
./gradlew build

# Run tests
./gradlew test

# Run application
./gradlew bootRun

# Build without tests
./gradlew build -x test
```

## API Endpoints

### Health Check
```bash
curl http://localhost:8002/actuator/health
```

### Gateway Routes
- `/api/base/**` -> Base Service
- `/api/sals/**` -> Sales Service
- `/api/tst/**` -> TST Service
- `/api/req/**` -> Request Service
