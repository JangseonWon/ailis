## base-service 개발 스타일 가이드 (Gemini용)

이 문서는 Gemini가 `base-service` 프로젝트의 개발 스타일과 규칙을 기억하고 향후 작업에 일관성 있게 적용하기 위한 가이드입니다.

### 1. 아키텍처 스타일
*   **헥사고날 아키텍처(Hexagonal Architecture) 또는 클린 아키텍처(Clean Architecture) 패턴**을 따릅니다.
*   각 계층의 역할이 명확하게 분리되어 있습니다.

### 2. 주요 기술 스택
*   **언어:** Kotlin
*   **프레임워크:** Spring Boot (WebFlux 기반)
*   **데이터베이스:** R2DBC (비동기 DB 접근), jOOQ (타입-세이프한 동적 쿼리 생성), Spring Data
*   **매핑:** MapStruct (DTO와 도메인 모델 간 변환)
*   **API 문서:** Swagger

### 3. 파일 구조 및 명명 규칙
*   **파일명 및 클래스명:** 모든 파일명과 클래스명은 **PascalCase**를 따릅니다. (예: `LoginLogController`, `ActionLogService`)
*   **패키지 구조:** 기능별로 `application`, `domain`, `adapter`, `shared` 등의 계층을 명확히 구분하고, 그 하위에 도메인(`userlog`, `actionlog`, `notification` 등)별로 패키지를 구성합니다.

| 역할 | 파일명 규칙 | 패키지 위치 | 설명                                                            |
| :--- | :--- | :--- |:--------------------------------------------------------------|
| **Controller** | `[도메인]Controller.kt` | `adapter.web` | API End-point 정의, HTTP 요청 처리                                  |
| **UseCase** | `[도메인]UseCase.kt` | `application.usecase` | 애플리케이션의 핵심 기능(유스케이스)을 정의하는 인터페이스                              |
| **Service** | `[도메인]Service.kt` | `application.service` | `UseCase` 인 자 터페이스의 구현체, 비즈니스 로직 수행                           |
| **Repository (Port)** | `[도메인]CustomRepository.kt` | `application.required.repository` | 데이터 영속성을 위한 인터페이스 (Port)                                      |
| **Repository (Adapter)** | `[도메인]RepositoryImpl.kt` | `adapter.repository` | `CustomRepository` 인터페이스의 구현체, jOOQ와 Spring Data 사용 (Adapter) |
| **Domain Model** | `[도메인].kt` | `domain.model` | 핵심 도메인 객체, 비즈니스 로직 포함 (Persistable 구현)                        |
| **DTO (Request - Command)** | `[도메인]RegisterCommand.kt` | `application.dto.request.[도메인]` | 등록/수정 등 CUD 요청 데이터 (예: `LoginLogRegisterCommand`)             |
| **DTO (Request - Search)** | `[도메인]SearchParam.kt` | `application.dto.request.[도메인]` | 조회(검색) 요청 데이터                                                 |
| **DTO (Response)** | `[도메인]Response.kt` | `application.dto.response.[도메인]` | 응답 데이터                                                        |
| **Mapper** | `[도메인]Mapper.kt` | `shared.mapper` | 도메인 모델과 DTO 간의 변환 로직                                          |

### 4. 구현 패턴 및 스타일
*   **쿼리 구성 및 실행:**
    *   `DSLContext`로 jOOQ 쿼리를 구성합니다.
    *   `DatabaseClient`로 쿼리를 실행합니다.
    *   **위치 기반 파라미터 바인딩**을 사용합니다 (`query.bindValues.forEachIndexed { index, value -> statement = statement.bind(index, value) }`).
*   **도메인 모델:**
    *   `org.springframework.data.domain.Persistable` 인터페이스를 구현하여 엔티티의 신규 여부(`isNew()`)를 관리합니다.
    *   `setAsNew()`와 같은 메서드를 통해 신규 상태를 명시적으로 설정합니다.
*   **DTO 사용:**
    *   등록/수정 요청 시에는 `[도메인]RegisterCommand`와 같은 Command DTO를 사용합니다.
    *   응답 시에는 `[도메인]Response` DTO를 사용합니다.
*   **매퍼 사용:**
    *   `MapStruct`를 사용하여 도메인 모델과 DTO 간의 변환을 처리합니다.
*   **유틸리티 함수:**
    *   **Config 또는 공통 유틸 파일은 절대 생성하지 않습니다.**
    *   모든 유틸 함수는 관련 `Repository` 또는 `Service` 내부의 `private` 함수로 처리합니다.
*   **비동기 처리:**
    *   Kotlin Coroutine + Flow 기반의 비동기 방식을 유지합니다.
*   **공통 컴포넌트 및 공유 코드 수정 금지:**
    *   `shared` 디렉토리 내의 파일 (예: `useApi.ts`, `shared.dto.d.ts`)이나 `ApiDataTable`과 같은 공통 컴포넌트는 사용자님의 명시적인 허락 없이는 절대 임의로 수정하지 않습니다. 이러한 파일들은 협업 환경에서 다른 개발자들에게 영향을 미칠 수 있으므로, 수정이 필요할 경우 반드시 사용자님께 먼저 보고하고 허락을 구합니다.

### 5. 특이사항
*   **`adminlog` 관련 코드 변경 금지:** `adminlog` 기능과 관련된 파일이나 코드는 절대 수정하지 않습니다.

### Gemini Performance & Learning Log

This section documents key learnings and strategies for improving Gemini's performance and accuracy in software engineering tasks within this project.

**Learning from Recent Interaction (Batch Functionality Refinement):**

*   **Strict Adherence to Project Patterns:** It is crucial to deeply analyze and strictly follow established project patterns (e.g., `actionlog` module's repository-to-DTO mapping) rather than making assumptions or applying generic solutions.
*   **Thorough Cross-referencing:** When a change is made in one part of the codebase (e.g., a return type in an implementation), all dependent files (interfaces, services, mappers, DTOs) must be immediately and rigorously cross-referenced and updated for consistency.
*   **Precise DTO vs. Domain Model Distinction:** Understanding the exact purpose and content of DTOs (for presentation/API) versus domain models (for business logic/persistence) is paramount, especially when dealing with `JOIN` operations. Fields derived from `JOIN`s should typically reside in DTOs, not domain models.
*   **Explicit Verification of Assumptions:** Assumptions about file content or structure (e.g., presence of fields in DTOs) must always be explicitly verified by re-reading the relevant files.
*   **MapStruct Limitations:** MapStruct's capabilities for mapping `Map<String, Any>` to complex DTOs are limited without explicit helper methods or custom converters. Manual mapping within the repository (as seen in `actionlog`) is a viable and sometimes necessary alternative.

**Commitment to Improvement:**

Gemini is committed to reducing errors, increasing efficiency, and providing more accurate and context-aware assistance in future interactions. This includes:
*   Implementing more robust internal verification steps.
*   Prioritizing deep analysis of user-provided patterns and instructions.
*   Proactively identifying potential cascading effects of changes.
*   Learning from every piece of feedback to refine its understanding of the project's unique conventions.



