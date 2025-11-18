# BO Gateway Service Context

## Service Overview
BO Gateway is the API Gateway service for BackOffice operations in the AILIS system. It serves as the central entry point for all BackOffice API requests, handling authentication, authorization, and routing to appropriate microservices.

## Architecture & Technology Stack

### Core Technology
- **Framework**: Spring Cloud Gateway with WebFlux
- **Language**: Kotlin with JDK 21
- **Reactive**: Kotlin Coroutines + Project Reactor
- **Security**: Spring Security for auth/authz
- **Configuration**: Spring Cloud Config integration

### Dependencies
- Spring Boot 3.5.5
- Spring Cloud 2025.0.0
- Jackson Kotlin Module
- IDR System custom libraries (comm-on)

## Architecture

This follows Clean Architecture principles for API Gateway operations.

### Clean Architecture Layers
```
bo-gateway/src/main/kotlin/com/idrsys/ailis/bogateway/
├── domain/                    # Business entities and core logic
│   ├── model/                 # Domain models (User, Role, Permission, etc.)
│   ├── service/               # Domain services
│   └── enums/                 # Domain enums
├── application/               # Use cases and application services
│   ├── dto/                   # Application DTOs
│   │   ├── request/           # Request DTOs (*Commands.kt, *Queries.kt)
│   │   └── response/          # Response DTOs (*Responses.kt)
│   ├── service/               # Application service implementations
│   ├── usecase/               # Use case interfaces
│   └── required/              # Interfaces for external dependencies (outbound ports)
├── adapter/                   # External interface adapters (I/O boundaries)
│   ├── persistence/           # Data access implementations
│   ├── repository/            # Repository implementations
│   ├── web/                   # Gateway filters and route configurations
│   └── external/              # External service clients
├── infrastructure/            # Infrastructure and framework configurations
│   └── config/                # Spring configuration
└── shared/                    # Shared utilities and common code
    ├── exception/             # Custom exceptions
    ├── util/                  # Utility classes
    └── constant/              # Constants
```

## Service Responsibilities

### Primary Functions
- **Authentication**: Verify user identity for BO requests
- **Authorization**: Check user permissions for requested resources
- **Routing**: Direct requests to appropriate backend services
- **Load Balancing**: Distribute traffic across service instances
- **Cross-cutting Concerns**: Logging, monitoring, error handling

### Gateway Features
- Reactive request handling with WebFlux
- JWT token validation and user context extraction
- Role-based access control (RBAC)
- Request/response transformation
- Circuit breaker patterns
- Rate limiting capabilities

## Development Guidelines

### Clean Architecture Principles
- **Dependency Rule**: Dependencies point inward (Domain ← Application ← Adapter)
- **Domain Layer**: Contains business logic, independent of frameworks
- **Application Layer**: Orchestrates domain logic and external interactions
- **Adapter Layer**: Handles technical concerns (web, persistence, external APIs)
- **Ports & Adapters**: Use application.required interfaces for external dependencies

### Code Standards
- Follow reactive programming patterns consistently
- Implement proper error handling for async operations
- Use Kotlin coroutines for non-blocking operations
- Maintain security best practices
- Separate concerns according to Clean Architecture layers

### Security Considerations
- **JWT Validation**: Verify token signature and expiration
- **Role Mapping**: Map user roles to service permissions
- **CORS Configuration**: Proper cross-origin setup for BO frontend
- **SSL/TLS**: Enforce HTTPS in production environments

### Integration Patterns
- Route to backend services via service discovery
- Implement circuit breaker for service resilience
- Use reactive streams for request forwarding
- Handle service timeouts gracefully
- Define external service interfaces in application.required package
- Implement external service clients in adapter.external package

## Configuration Management
- All configurations managed via Spring Cloud Config Server
- Environment-specific profiles support (local, dev, prod)
- Encrypted sensitive configuration values

## Testing Strategy
- **Unit Tests**: Gateway filters and security components
- **Integration Tests**: End-to-end request routing
- **Security Tests**: Authentication and authorization flows
- **Performance Tests**: Load testing gateway throughput

## Important Notes
- This gateway only serves BackOffice (BO) requests
- All backend services must be accessed through this gateway
- Implements centralized security for BO operations
- Maintains session state for authenticated users

## Communication Rules
**CRITICAL**: Always respond in Korean (한국어) unless specifically requested otherwise. This applies to all conversations, explanations, and technical discussions about the BO Gateway service.

## Commands
```bash
# Build and test
./gradlew build
./gradlew test

# Run locally
./gradlew bootRun

# Check dependencies
./gradlew dependencies
```
