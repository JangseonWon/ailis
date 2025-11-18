# sales-service 개발 가이드 (Gemini용)

이 문서는 `sales-service` 프로젝트의 아키텍처, 코딩 컨벤션, 상세 구현 패턴을 정의합니다. Gemini는 이 가이드를 기준으로 모든 코드를 생성하고 수정해야 합니다. 이 가이드는 최근의 상호작용을 통해 발견된 정확한 규칙들을 반영하여 업데이트되었습니다.

## 1. 핵심 아키텍처: 헥사고날 아키텍처 (Hexagonal Architecture)

- **Ports & Adapters** 원칙을 엄격히 준수합니다.
- `domain`, `application`, `adapter`, `shared` 계층 간의 역할과 의존성 방향이 명확하게 분리되어 있습니다.

## 2. 주요 기술 스택

- **언어:** Kotlin
- **프레임워크:** Spring Boot (WebFlux 기반)
- **비동기:** Kotlin Coroutines (`suspend` 함수, `Flow`)
- **데이터베이스:** PostgreSQL, R2DBC
- **쿼리 빌더:** jOOQ (동적 쿼리 생성)
- **매핑:** MapStruct (DTO ↔ Domain 변환)

## 3. 파일 구조 및 네이밍 규칙

모든 파일과 클래스명은 **PascalCase**를 따릅니다. 패키지 구조는 아키텍처 계층을 기반으로 하며, 일부 계층에서만 도메인별 하위 패키지를 사용합니다.

| 역할 | 파일명 규칙 | 패키지 경로 | 설명 |
| :--- | :--- | :--- | :--- |
| **Controller** | `[Domain]Controller.kt` | `adapter.web` | API End-point. 도메인별 폴더 **없음**. |
| **UseCase** | `[Domain]UseCase.kt` | `application.usecase.[domain]` | 비즈니스 로직 인터페이스. 도메인별 폴더 **있음**. |
| **Service** | `[Domain]Service.kt` | `application.service` | UseCase 구현체. 도메인별 폴더 **없음**. |
| **Domain Model** | `[Domain].kt` | `domain.model` | 도메인 엔티티. 도메인별 폴더 **없음**. |
| **DTO (Request)** | `[Domain]Command.kt`, `[Domain]SearchParam.kt` | `application.dto.request.[domain]` | 요청 DTO. 도메인별 폴더 **있음**. |
| **DTO (Response)** | `[Domain]Response.kt` | `application.dto.response` | 응답 DTO. 도메인별 폴더 **없음**. |
| **DTO (Query)** | `[Domain]Query.kt` | `application.dto.query` | Repository→Service 전달용 DTO. 도메인별 폴더 **없음**. |
| **Mapper** | `[Domain]Mapper.kt` | `shared.mapper` | MapStruct 매퍼. 도메인별 폴더 **없음**. |
| **RowMapper** | `[Domain]RowMapper.kt` | `adapter.persistence.mapper` | R2DBC `Row` 매핑 함수. 도메인별 폴더 **없음**. |
| **Repo (Port, CUD)** | `[Domain]Repository.kt` | `application.required.repository.[domain]` | CUD용 수동 정의 인터페이스. 도메인별 폴더 **있음**. |
| **Repo (Port, Query)** | `[Domain]CustomRepository.kt` | `application.required.repository.[domain]` | 조회용 jOOQ 인터페이스. 도메인별 폴더 **있음**. |
| **Repo (Adapter, CUD)** | `[Domain]RepositoryImpl.kt` | `adapter.repository.[domain]` | CUD 구현체 (위임 패턴 사용). 도메인별 폴더 **있음**. |
| **Repo (Adapter, Query)**| `[Domain]CustomRepositoryImpl.kt` | `adapter.repository.[domain]` | jOOQ 쿼리 구현체. 도메인별 폴더 **있음**. |

## 4. 핵심 구현 패턴

### 4.1. CUD Repository 위임 패턴 (Delegation Pattern)

CUD(Create, Update, Delete) Repository는 3개의 구성요소로 이루어진 특별한 위임 패턴을 사용합니다.

1.  **`[Domain]Repository` (in `application.required.repository.[domain]`)**
    - `suspend fun save(...)`, `suspend fun findById(...)` 등 필요한 메소드만 **수동으로 정의**하는 public 인터페이스입니다.
    - **절대 `CoroutineCrudRepository`를 상속하지 않습니다.**

2.  **`[Domain]RepositoryImpl` (in `adapter.repository.[domain]`)**
    - `[Domain]Repository`의 public 구현 클래스입니다.
    - 이 클래스는 아래 3번에서 정의된 `[Domain]DataRepository`를 주입받아, 모든 CUD 동작을 실제 `CoroutineCrudRepository`의 메소드에 **위임(delegate)**합니다.

3.  **`[Domain]DataRepository` (in `adapter.repository.[domain]`)**
    - `[Domain]RepositoryImpl.kt` 파일 **안에** 함께 정의되는 **`interface`** 입니다.
    - 이 인터페이스는 `CoroutineCrudRepository<[Domain], ID>`를 상속받아 Spring Data R2DBC의 자동 구현 기능을 활용합니다.
    - 가시성은 `public` 또는 `default`이며, `internal` 키워드는 사용하지 않습니다.

**예시: `CustAddInfoRepositoryImpl.kt`**
```kotlin
'package com.idrsys.ailis.sales.adapter.repository.custaddinfo

// ... imports

// 3. CoroutineCrudRepository를 상속하는 내부용 인터페이스
@Repository
interface CustAddInfoDataRepository : CoroutineCrudRepository<CustAddInfo, Long>

// 2. public 구현 클래스 (내부 인터페이스를 주입받아 위임)
@Repository
class CustAddInfoRepositoryImpl(
    private val dataRepository: CustAddInfoDataRepository
) : CustAddInfoRepository { // 1. 수동 정의한 public 인터페이스를 구현

    override suspend fun findById(id: Long): CustAddInfo? {
        return dataRepository.findById(id) // 실제 동작은 dataRepository에 위임
    }

    override suspend fun save(custAddInfo: CustAddInfo): CustAddInfo {
        return dataRepository.save(custAddInfo) // 실제 동작은 dataRepository에 위임
    }
}
```

### 4.2. 도메인 모델 규칙

- 도메인 모델은 `data class`가 아닌 **일반 클래스**로 작성합니다.
- `@Table`, `@Id` 등 Spring Data R2DBC 어노테이션을 사용합니다.
- `Persistable<ID>` 인터페이스를 구현하여 `isNew()` 로직을 직접 관리합니다.

### 4.3. DTO 흐름 규칙

- **Controller → Service:** `*Command.kt` 또는 `*SearchParam.kt` DTO 사용
- **Repository → Service:**
    - **CUD:** `Domain` 모델 객체 사용 (`[Domain]Repository`를 통해)
    - **복잡한 조회:** `*Query.kt` DTO 사용 (`[Domain]CustomRepository`를 통해)
- **Service → Controller:** `*Response.kt` DTO 사용