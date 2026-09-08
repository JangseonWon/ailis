# ailis 시스템 구성도

## 서비스 간 연관관계

```mermaid
flowchart TB
    subgraph CLIENT["클라이언트"]
        BO_UI["BO UI\nBack Office"]
        FO_UI["FO UI\nFront Office"]
        EXT_CLI["외부 시스템\nLIMS / 파트너"]
    end

    subgraph GW["Gateway Layer"]
        BO_GW["bo-gateway\n:8001"]
        FO_GW["fo-gateway\n:8002"]
        EX_GW["ex-gateway\n:8100"]
    end

    subgraph BO_SVC["BO Services"]
        BASE["base-service\n/api/base/**"]
        SALES["sales-service\n/api/sals/**"]
        TST["test-service\n/api/tst/**"]
        REQ["req-service\n/api/req/**"]
        DCOLL["data-coll-service\nLIMS 수집"]
    end

    subgraph FO_SVC["FO Services"]
        FO_BASE["fo-base-service\n/api/base/** /api/ai/**"]
        FO_TST["fo-tst-service\n/api/tst/**"]
        FO_SALES["fo-sales-service\n/api/sals/**"]
    end

    subgraph EXT_API["External API"]
        GCGN["GCGN API\n유전체 서비스"]
        LIMS["LIMS\n검사결과 수신"]
    end

    subgraph INFRA["Infrastructure"]
        CFG["config-service\nSpring Cloud Config"]
        DB[("PostgreSQL\nbase_scm · tst_scm · sales_scm")]
        REDIS[("Redis Cluster\n세션/캐시")]
    end

    %% 클라이언트 → 게이트웨이
    BO_UI  --> BO_GW
    FO_UI  --> FO_GW
    EXT_CLI --> EX_GW

    %% bo-gateway 라우팅
    BO_GW -->|"/api/base/**"| BASE
    BO_GW -->|"/api/sals/**"| SALES
    BO_GW -->|"/api/tst/**"| TST
    BO_GW -->|"/api/req/**"| REQ

    %% fo-gateway 라우팅
    FO_GW -->|"/api/base/** /api/ai/**"| FO_BASE
    FO_GW -->|"/api/tst/**"| FO_TST
    FO_GW -->|"/api/sals/**"| FO_SALES

    %% ex-gateway 라우팅
    EX_GW --> REQ
    EX_GW --> TST
    EX_GW --> SALES
    EX_GW --> BASE

    %% 서비스 간 호출 (ServiceClient 기반)
    REQ   -->|BaseServiceClient|  BASE
    REQ   -->|SalesServiceClient| SALES
    REQ   -->|TstServiceClient|   TST
    REQ   -->|DataCollServiceClient| DCOLL

    TST   -->|BaseServiceClient|  BASE
    TST   -->|ReqServiceClient|   REQ
    TST   -->|SalesServiceClient| SALES

    SALES -->|BaseServiceClient|  BASE
    SALES -->|ReqServiceClient|   REQ
    SALES -->|TstServiceClient|   TST

    DCOLL -->|BaseServiceClient|  BASE
    DCOLL -->|SalesServiceClient| SALES
    DCOLL -->|ReqLimsServiceClient| REQ

    FO_TST -->|BaseServiceClient|  FO_BASE
    FO_TST -->|SalesServiceClient| SALES

    EX_GW -->|GcgnServiceClient| GCGN
    DCOLL --> LIMS

    %% DB (공유)
    BASE  --> DB
    SALES --> DB
    TST   --> DB
    REQ   --> DB
    DCOLL --> DB
    FO_BASE  --> DB
    FO_TST   --> DB
    FO_SALES --> DB

    %% Redis (게이트웨이 세션)
    BO_GW -.->|세션| REDIS
    FO_GW -.->|세션| REDIS

    %% Config
    CFG -.->|설정 제공| BASE & SALES & TST & REQ & DCOLL
    CFG -.->|설정 제공| FO_BASE & FO_TST & FO_SALES
    CFG -.->|설정 제공| BO_GW & FO_GW & EX_GW
```

## 서비스 역할 요약

| 서비스 | 역할 | 포트 |
|--------|------|------|
| bo-gateway | BO 진입점, 인증/라우팅 | 8001 |
| fo-gateway | FO 진입점, 인증/라우팅 | 8002 |
| ex-gateway | 외부 파트너/LIMS 진입점 | 8100 |
| base-service | 공통 기반 (사용자/권한/코드/부서) | - |
| req-service | 검사의뢰 관리 | - |
| test-service | 검사 수행/결과 관리 | - |
| sales-service | 영업/수납/청구 관리 | - |
| data-coll-service | LIMS 결과 수집 배치 | - |
| fo-base-service | FO 공통 기반 + AI Chat | - |
| fo-tst-service | FO 검사결과 조회 | - |
| fo-sales-service | FO 영업 정보 조회 | - |
| config-service | Spring Cloud Config 서버 | - |

## DB 스키마 공유 구조

| 스키마 | 주요 사용 서비스 |
|--------|----------------|
| base_scm | base-service, fo-base-service |
| tst_scm | req-service, test-service, fo-tst-service, data-coll-service |
| sales_scm | sales-service, fo-sales-service |
