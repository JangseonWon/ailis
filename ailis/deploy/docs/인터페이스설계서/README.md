# 인터페이스 설계서 관리 가이드

ex-gateway 서비스의 모든 인바운드/아웃바운드 인터페이스를 소스코드 기반으로 문서화한 인터페이스 설계서입니다. [API명세서](../API명세서/README.md)가 Controller 단위 스펙이라면, 이 문서는 **연동 대상 시스템 관점**에서 데이터 흐름과 프로토콜을 정리합니다.

## 폴더 구조

```
인터페이스설계서/
├── index.html              # 전체 인터페이스 목차 (인바운드/아웃바운드/공통 그룹핑)
├── interfaces/
│   ├── inbound-labs.html       # Labs 의뢰 API (GCLabs → ex-gateway)
│   ├── inbound-lims.html       # LIMS 결과 API (LIMS → ex-gateway)
│   ├── inbound-partner.html    # Partner 의뢰 API (건협/GCCL/세브란스)
│   ├── inbound-imed.html       # i-MED 문서 업로드 API
│   ├── inbound-bifile.html     # BI 파일 등록/다운로드 API
│   ├── outbound-gcgn.html      # GCLabs Genome API (결과 전송)
│   ├── outbound-req.html       # req-service 내부 연동
│   ├── outbound-sales.html     # sales-service 내부 연동
│   ├── outbound-base.html      # base-service 내부 연동
│   ├── outbound-tst.html       # tst-service 내부 연동
│   ├── auth.html               # 인증/인가 체계
│   └── error.html              # 에러 처리/공통 응답
└── README.md                   # 이 문서
```

- 정적 HTML이라 별도 빌드/서버 없이 브라우저로 `index.html`을 열면 바로 탐색 가능합니다.
- 로컬 미리보기: `python -m http.server 8931`을 이 폴더에서 띄우고 확인.

## 명명 규칙

- `inbound-{시스템슬러그}.html` : 외부 → ex-gateway 방향 인터페이스
- `outbound-{서비스슬러그}.html` : ex-gateway → 내부/외부 서비스 방향 인터페이스
- `auth.html`, `error.html` : 공통 인프라 문서

## 페이지 구성

1. **Breadcrumb**: `인터페이스 목록 › {방향} › {인터페이스명}`
2. **개요 카드**: 연동 대상 시스템, 방향, 인증 방식, Base URL 등 요약
3. **엔드포인트별 카드**: HTTP Method 배지 + 전체 경로 + 설명 + Request/Response 테이블
4. **비고**: 재시도 정책, 타임아웃, 특이사항 등

## 인터페이스 추가/변경 시

1. 대상 소스코드(Controller, Service Client, DTO)를 확인합니다.
2. 기존 파일을 복사해서 카드 내용을 채웁니다.
3. DTO/애노테이션에 설명이 없는 필드는 추정하지 말고 `⚠ 미확인`으로 표시합니다.
4. `index.html`의 해당 섹션에 링크를 추가하고 엔드포인트 개수를 갱신합니다.
5. 로컬 서버로 목차 → 상세 페이지 이동이 정상인지 확인합니다.

## 체크리스트 (PR 올리기 전)

- [ ] 엔드포인트의 verb/path가 실제 소스코드와 일치하는가
- [ ] Request/Response 필드의 필수 여부가 DTO와 일치하는가
- [ ] 확인 안 된 설명은 추정 없이 "⚠ 미확인"으로 표기했는가
- [ ] `index.html`의 엔드포인트 개수·링크가 최신 상태인가
- [ ] 로컬 서버로 목차 ↔ 상세 페이지 이동이 정상 동작하는가
