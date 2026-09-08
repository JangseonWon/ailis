# sales-service Development Guide for Gemini

This document summarizes the established coding conventions, architectural patterns, and technical stack observed in the `sales-service` project, specifically through the analysis of the `cust` module. This guide will serve as a reference for Gemini to ensure consistency and adherence to project standards in future development tasks.

## 1. Core Architectural Pattern: Hexagonal/Clean Architecture

The `sales-service` rigorously follows the Hexagonal Architecture (also known as Ports and Adapters) or Clean Architecture principles. This is evident in its clear separation of concerns across `domain`, `application`, `adapter`, and `shared` layers.

## 2. Key Technology Stack

*   **Language**: Kotlin
*   **Framework**: Spring Boot 3.5 + Spring WebFlux
*   **Reactive**: Kotlin Coroutines for asynchronous operations
*   **Database**: PostgreSQL with R2DBC (reactive database access)
*   **Query Builder**: jOOQ (for type-safe and dynamic query generation)
*   **Mapping**: MapStruct (for DTO and domain model transformations)
*   **API Documentation**: Swagger

## 3. File Structure and Naming Conventions

The project structure is organized by architectural layers, with domain-specific modules nested within these layers. All file and class names adhere to **PascalCase**.

```
req-service/src/main/kotlin/com/idrsys/ailis/req/
├── adapter/                   # External interface adapters
│   ├── external/              # External service clients (e.g., BaseServiceClient.kt)
│   ├── persistence/           # jOOQ-specific mappers/utilities
│   │   └── mapper/            # Row-to-DTO/Domain mapper functions (e.g., PatientMapper.kt)
│   ├── repository/
│   │   └── [domain]/          # Repository implementations (Adapters) (e.g., PatientCustomRepositoryImpl.kt)
│   └── web/                   # REST Controllers (e.g., PatientController.kt)
├── application/               # Use cases and application services
│   ├── dto/
│   │   ├── query/             # Query DTOs (e.g., PatientQuery.kt - contains PatientInfo, etc.)
│   │   ├── request/
│   │   │   └── [domain]/      # Request DTOs (e.g., PatientSearchParam.kt, PatientCommand.kt)
│   │   └── response/          # Response DTOs (e.g., PatientResponse.kt - contains multiple response classes)
│   ├── required/
│   │   └── repository/
│   │       └── [domain]/      # Repository interfaces (Ports) (e.g., PatientCustomRepository.kt)
│   ├── service/               # Application Service implementations (e.g., PatientService.kt)
│   └── usecase/               # Use Case interfaces (e.g., PatientUseCase.kt)
├── domain/                    # Business entities and core logic
│   └── model/                 # Domain models (e.g., Patient.kt)
└── shared/                    # Shared utilities and common code
    └── mapper/
        └── [domain]/          # MapStruct Mappers (e.g., PatientMapper.kt)
```

**Naming Rules:**

*   **Controller**: `[Domain]Controller.kt` (e.g., `PatientController.kt`)
*   **UseCase**: `[Domain]UseCase.kt` (e.g., `PatientUseCase.kt`)
*   **Service**: `[Domain]Service.kt` (e.g., `PatientService.kt`)
*   **Repository (Port)**: `[Domain]CustomRepository.kt` (e.g., `PatientCustomRepository.kt`)
*   **Repository (Adapter)**: `[Domain]CustomRepositoryImpl.kt` (e.g., `PatientCustomRepositoryImpl.kt`)
*   **Domain Model**: `[Domain].kt` (e.g., `Patient.kt`)
*   **DTO (Request - Command)**: `[Domain]Command.kt` (e.g., `PatientCommand.kt`)
*   **DTO (Request - Search)**: `[Domain]SearchParam.kt` (e.g., `PatientSearchParam.kt`)
*   **DTO (Query)**: `[Domain]Query.kt` (e.g., `PatientQuery.kt` - contains multiple query data classes)
*   **DTO (Response)**: `[Domain]Response.kt` (e.g., `PatientResponse.kt` - contains multiple response data classes)
*   **Mapper (Persistence)**: `[Domain]Mapper.kt` (e.g., `PatientMapper.kt` for Row mappers)
*   **Mapper (MapStruct)**: `[Domain]Mapper.kt` (e.g., `PatientMapper.kt` for object transformations)
*   **ServiceClient**: `[Domain]ServiceClient.kt` (e.g., `BaseServiceClient.kt`)

## 4. Implementation Patterns and Style

*   **Reactive Programming**: Consistent use of Kotlin Coroutines (`suspend` functions, `Flow`) for non-blocking operations.
*   **jOOQ for Querying**:
    *   `DSLContext` is used to build type-safe SQL queries.
    *   `generated.jooq.Tables` are used for table and field references.
    *   Dynamic `Condition` building for search parameters.
    *   **Parameter Binding**: `databaseClient.sql(query.sql)` followed by `query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }` is the standard for binding parameters to R2DBC `DatabaseClient`.
*   **R2DBC for Data Access**: `DatabaseClient` is used for executing queries and mapping results.
*   **MapStruct for Mapping**: Used for converting between domain models, query DTOs, and response DTOs.
*   **Pagination**: Handled using `org.springframework.data.domain.Pageable` and `PageImpl`.
*   **Excel Export**: Utilizes `ReactiveExcelWriter` and `@ExcelColumn` annotations on response DTOs.
*   **Dependency Injection**: Constructor injection is preferred.

## 5. Gemini-Specific Coding Guidelines

To avoid subtle mistakes and ensure strict adherence to project-specific implementation styles, the following rules must be followed:

*   **Repository Responsibility Rule:**
    *   Interfaces in `application/required/repository` are strictly separated by responsibility.
    *   `[Domain]CustomRepository` is exclusively for **SELECT** queries (e.g., `find...`, `count...`).
    *   `[Domain]Repository` is exclusively for **CUD** operations (e.g., `save`, `delete`).

*   **Row Mapper Implementation Rule:**
    *   When creating Row-to-DTO/Domain mapper functions, they must be located in a dedicated file within the `adapter/persistence/mapper` package (e.g., `MyObjectMapper.kt`).
    *   The function must be an `internal` top-level extension function on `io.r2dbc.spi.Row`.
    *   **Crucially**, each field in the target object must be mapped directly from the `Row` by calling `this.get("column_name", Type::class.java)`. Do **not** create an intermediate jOOQ record object within the mapper function.

*   **File and Class Naming:**
    *   Each `.kt` file should contain only one primary public class or interface, and the file name must match it.
    *   For files containing only top-level functions (like row mappers), the file name should describe its purpose (e.g., `ContractWithDetailsMapper.kt`).
    *   When creating new modules, always prefer that file names and class/interface names match, even if existing modules have inconsistencies (e.g., `cust` module's `CustCommand.kt` file containing `CustUpdateCommand` class).

*   **Domain Model Property Declaration Rule:**
    *   The `@Id` annotated property for the primary key must be declared as `val`.
    *   Properties that are part of a `unique` constraint in the database table, along with the `@Id` property, should also be declared as `val`.
    *   All other properties should be declared as `var` with a `private set` to allow internal modification while restricting external direct assignment.

*   **jOOQ Table Object Reference Rule:**
    *   When referencing jOOQ generated table objects within a repository, always import the specific table singleton instance (e.g., `import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT`).
    *   Directly use the imported singleton (e.g., `RBS_PATIENT.FIELD_NAME`) instead of referencing it via the `Tables` class (e.g., `Tables.RBS_PATIENT.FIELD_NAME`) or assigning `Tables.RBS_PATIENT` to a local variable.
    *   This ensures consistent query rendering, particularly for `LIMIT` and `OFFSET` clauses, preventing `IndexOutOfBoundsException` issues due to parameter binding mismatches.

## 6. Mapper Types and Usage Patterns

The req-service uses **two distinct types of mappers** for different transformation purposes. Understanding when to use each is critical for maintaining architectural boundaries.

### 6.1. Persistence Mapper (adapter/persistence/mapper)

**Purpose**: Maps database query results to DTOs

**Type**: Manual R2DBC Row Mapper

**Location**: `adapter/persistence/mapper/`

**Implementation Style**:
```kotlin
package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import io.r2dbc.spi.Row
import java.time.LocalDateTime

/**
 * Maps a [Row] to a [PatientInfo] object.
 */
internal fun Row.toPatientInfo(): PatientInfo {
    return PatientInfo(
        patientId = this.get("patient_id", String::class.java)!!,
        patNm = this.get("pat_nm", String::class.java),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!
    )
}
```

**Key Characteristics**:
- Extension function on `io.r2dbc.spi.Row`
- `internal` visibility (package-private)
- Direct field-by-field mapping from database row
- Used exclusively in repository implementations
- Hand-written (not code-generated)

**When to Use**:
- ✅ Reading from database via R2DBC `DatabaseClient`
- ✅ In `[Domain]CustomRepositoryImpl` classes
- ✅ Mapping query results to Query DTOs

**Example Usage in Repository**:
```kotlin
override suspend fun findPatientById(id: String): PatientInfo? {
    return databaseClient
        .sql("SELECT * FROM rbs_patient WHERE patient_id = :id")
        .bind("id", id)
        .map { row -> row.toPatientInfo() }  // <- Using persistence mapper
        .awaitFirstOrNull()
}
```

---

### 6.2. MapStruct Mapper (shared/mapper)

**Purpose**: Transforms between application objects (Commands, DTOs, Domain models, Responses)

**Type**: MapStruct Code-Generated Mapper

**Location**: `shared/mapper/[domain]/`

**Implementation Style**:
```kotlin
package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.request.patient.PatientRegisterCommand
import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.response.PatientResponse
import com.idrsys.ailis.req.domain.model.Patient
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings

@Mapper(componentModel = "spring")
abstract class PatientMapper {

    // Command → Domain Model
    @Mappings(
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now")
    )
    abstract fun toDomain(
        command: PatientRegisterCommand,
        creator: String,
        now: LocalDateTime
    ): Patient

    // Query DTO → Response DTO
    abstract fun toResponse(info: PatientInfo): PatientResponse
}
```

**Key Characteristics**:
- Abstract class with `@Mapper(componentModel = "spring")` annotation
- Code-generated at compile time by MapStruct
- Spring-managed bean (injectable)
- Used in application/service layer
- Handles complex object transformations

**When to Use**:
- ✅ Command → Domain Model (in services)
- ✅ Domain Model → Response DTO (in services)
- ✅ Query DTO → Response DTO (in services/controllers)
- ✅ Any object-to-object transformation in business logic

**Example Usage in Service**:
```kotlin
@Service
class PatientService(
    private val patientMapper: PatientMapper,  // <- Injected MapStruct mapper
    private val patientRepository: PatientRepository
) : PatientUseCase {

    override suspend fun registerPatient(command: PatientRegisterCommand, creator: String): String {
        val patient = patientMapper.toDomain(command, creator, LocalDateTime.now())
        return patientRepository.save(patient).patientId
    }
}
```

---

### 6.3. Decision Matrix: Which Mapper to Use?

| Scenario | Mapper Type | Location | Example |
|----------|-------------|----------|---------|
| Reading from database | **Persistence Mapper** | `adapter/persistence/mapper` | `Row.toPatientInfo()` |
| Repository query results | **Persistence Mapper** | `adapter/persistence/mapper` | `Row.toPatientDetail()` |
| Command → Domain | **MapStruct Mapper** | `shared/mapper` | `mapper.toDomain(command)` |
| Domain → Response | **MapStruct Mapper** | `shared/mapper` | `mapper.toResponse(domain)` |
| Query DTO → Response | **MapStruct Mapper** | `shared/mapper` | `mapper.toListResponse(queryDto)` |
| DTO ↔ DTO transformation | **MapStruct Mapper** | `shared/mapper` | `mapper.transform(dto)` |

---

### 6.4. Common Mistakes to Avoid

❌ **Don't use MapStruct for database row mapping**:
```kotlin
// WRONG - MapStruct cannot map from R2DBC Row
@Mapper
abstract class PatientMapper {
    abstract fun fromRow(row: Row): Patient  // This won't work!
}
```

❌ **Don't create manual mappers for object transformations**:
```kotlin
// WRONG - Use MapStruct instead
fun PatientInfo.toResponse(): PatientResponse {
    return PatientResponse(
        patientId = this.patientId,
        patNm = this.patNm,
        // ... tedious manual mapping
    )
}
```

✅ **Correct pattern**:
- Use **persistence mappers** for `Row → DTO` (in repositories)
- Use **MapStruct mappers** for all other transformations (in services)