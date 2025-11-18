# Base Service Context

## Service Overview
Base Service is the foundational microservice in the AILIS system responsible for managing common system data and reference information. It provides centralized management of system codes, user roles, permissions, organizational structures, and test directory data that are shared across all other services.

## Architecture & Technology Stack

### Core Technology
- **Framework**: Spring Boot 3.5 + Spring WebFlux
- **Language**: Kotlin with JDK 21
- **Reactive**: Kotlin Coroutines for async operations
- **Database**: PostgreSQL with R2DBC + jOOQ for reactive data access
- **Configuration**: Spring Cloud Config integration

### Dependencies
- Spring Boot 3.5.5
- Spring WebFlux (reactive web framework)
- R2DBC PostgreSQL driver
- jOOQ reactive support
- Jackson Kotlin Module
- IDR System custom libraries (comm-on)

## Architecture

This follows Clean Architecture principles for domain-driven design with reactive patterns.

### Clean Architecture Layers
```
base-service/src/main/kotlin/com/idrsys/ailis/base/
├── domain/                    # Business entities and core logic
│   ├── model/                 # Domain models (SystemCode, Role, Permission, etc.)
│   ├── service/               # Domain services
│   ├── repository/            # Repository interfaces (inbound ports)
│   └── enums/                 # Domain enums
├── application/               # Use cases and application services
│   ├── dto/                   # Application DTOs
│   │   ├── request/           # Request DTOs (*Commands.kt, *Queries.kt)
│   │   └── response/          # Response DTOs (*Responses.kt)
│   ├── service/               # Application service implementations
│   ├── usecase/               # Use case interfaces
│   └── required/              # Interfaces for external dependencies (outbound ports)
├── adapter/                   # External interface adapters (I/O boundaries)
│   ├── persistence/           # R2DBC + jOOQ implementations
│   ├── repository/            # Repository implementations
│   ├── web/                   # REST controllers
│   └── external/              # External service clients
├── infrastructure/            # Infrastructure and framework configurations
│   └── config/                # Spring configuration, R2DBC setup
└── shared/                    # Shared utilities and common code
    ├── exception/             # Custom exceptions
    ├── util/                  # Utility classes
    └── constant/              # Constants and enums
```

## Service Responsibilities

### Primary Functions
- **System Code Management**: Manage hierarchical system codes for entire AILIS system
- **Role & Permission Management**: Define and maintain user roles and permissions mapping
- **Organization Management**: Handle organizational structures, departments, and hierarchies
- **Test Directory**: Maintain test catalog and test specification data
- **Reference Data**: Provide lookup data for other services (hospitals, suppliers, etc.)
- **BO Menu Management**: BackOffice menu structure and navigation data
- **Resource Management**: API endpoints and page permissions mapping

### Domain Entities
- **SystemCode**: Hierarchical code system (parent-child relationships)
- **Role**: User role definitions with permission mappings
- **Permission**: Granular permission definitions
- **Organization**: Organizational hierarchy (company → department → team)
- **TestDirectory**: Test catalog with specifications and parameters
- **User**: System user management (admin functions)
- **Menu**: BackOffice menu structure

## Development Guidelines

### Clean Architecture Principles
- **Dependency Rule**: Dependencies point inward (Domain ← Application ← Adapter)
- **Domain Layer**: Contains business logic, independent of frameworks
- **Application Layer**: Orchestrates domain logic and external interactions
- **Adapter Layer**: Handles technical concerns (web, persistence, external APIs)
- **Ports & Adapters**: Use domain.repository interfaces for data access

### Code Standards
- **TDD Approach**: Write tests first for domain logic
- **Reactive Patterns**: Use Kotlin coroutines consistently
- **Clean Architecture**: Maintain strict layer separation
- **Immutable Objects**: Prefer data classes and val properties
- **Error Handling**: Proper exception handling for reactive flows

### Database Design
- **Reactive Access**: Use R2DBC with jOOQ for type-safe queries
- **Schema Management**: Database DDL files in db-ddl/ directory
- **Audit Fields**: Created/updated timestamps and user tracking
- **Soft Deletes**: Use status flags instead of physical deletion
- **Hierarchical Data**: Support for tree structures (system codes, organizations)

### Testing Strategy
- **Unit Tests**: Mandatory for domain logic with TDD approach
- **Integration Tests**: Verify database interactions with test containers
- **Repository Tests**: Test R2DBC reactive query patterns
- **API Tests**: End-to-end testing through API Gateway

## Configuration Management
- All configurations managed via Spring Cloud Config Server
- Environment-specific profiles support (local, dev, prod)
- Database connection strings and credentials encrypted
- Service discovery configuration for microservice communication

## Integration Patterns
- **Event Publishing**: Notify other services of reference data changes
- **Data Synchronization**: Batch processes for data consistency
- **Cache Strategy**: Redis integration for frequently accessed reference data
- **External Service**: Define interfaces in application.required package
- **Service Clients**: Implement external clients in adapter.external package

## Important Notes
- This service is foundational - other services depend on its reference data
- Changes to system codes or permissions require careful impact analysis
- Hierarchical data queries should be optimized for performance
- All API access must go through API Gateway
- Maintain backward compatibility when modifying reference data structures

## Communication Rules
**CRITICAL**: Always respond in Korean (한국어) unless specifically requested otherwise. This applies to all conversations, explanations, and technical discussions about the Base Service.

## Commands
```bash
# Build and test
./gradlew build
./gradlew test

# Run locally
./gradlew bootRun

# Database setup
./gradlew flywayMigrate

# Check dependencies
./gradlew dependencies
```
