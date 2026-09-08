# Backend API 명세서 관리 가이드

AILIS 9개 마이크로서비스의 모든 REST Controller(`@RestController`)를 소스코드 기준으로 문서화한 swagger 스타일 API 명세서입니다. [화면명세서](../화면명세서/README.md)가 실 운영 화면 스크린샷 기반이라면, 이 문서는 **소스코드(springdoc 애노테이션 + Kotlin DTO)** 기반입니다. 컨트롤러/DTO가 바뀌면 문서도 같이 갱신해야 의미가 있습니다.

## 폴더 구조

```
API명세서/
├── index.html               # 전체 API 목차 (서비스별 그룹핑, 각 Controller 상세로 링크)
├── controllers/
│   ├── base-user.html        # Controller 상세 페이지 (파일명 규칙은 아래 참고)
│   ├── sales-billing.html
│   └── ...
└── README.md                 # 이 문서
```

- 정적 HTML이라 별도 빌드/서버 없이 브라우저로 `index.html`을 열면 바로 탐색 가능합니다.
- 로컬 미리보기: `python -m http.server 8931`을 이 폴더에서 띄우고 확인 (상대경로 검증 차원에서 권장).

## 명명 규칙

- `{서비스prefix}-{컨트롤러slug}.html`
  - prefix: `base-`(base-service), `fobase-`(fo-base-service), `sales-`(sales-service), `fosales-`(fo-sales-service), `req-`(req-service), `tst-`(tst-service), `fotst-`(fo-tst-service), `exgw-`(ex-gateway), `datacoll-`(data-coll-service)
  - slug: 컨트롤러 클래스명에서 `Controller` 제거 후 kebab-case (예: `TstRequestController` → `tstrequest`, `CustAddInfoController` → `cust-add-info`)
  - 내부(service-to-service) 컨트롤러는 `-inner` 접미사 유지 (예: `UserInnerController` → `base-user-inner.html`)

## 페이지 구성 (Controller 상세)

1. **Breadcrumb**: `API 목록 › {서비스명} › {컨트롤러명}`
2. **`<h1>`**: 클래스명 + `@Tag` 설명
3. **`.route`**: 클래스 `@RequestMapping` base path. 내부 API는 `<span class="badge">내부 API</span>` 표시
4. **엔드포인트별 `.card`**: HTTP 메서드 배지 + 전체 경로 + `@Operation` 설명, 그리고
   - Path/Query 파라미터 표 (이름/타입/필수/설명)
   - Request Body 표 (DTO 필드: 이름/타입/필수/설명) — 필수 판정은 Kotlin 널 비허용 & 기본값 없음 기준
   - Response 표 (반환 DTO 필드)
   - multipart/SSE 등 비JSON 엔드포인트는 명시적으로 표기
5. 여러 엔드포인트가 같은 DTO를 공유하면 페이지 하단에 "공통 스키마" 카드로 1회만 정의

## 새 Controller 추가 / 기존 Controller 변경 시

1. 대상 `*Controller.kt` 파일과, 그 안에서 참조하는 request/response DTO(`application/dto/**`), enum(`domain/enums/**`)을 확인합니다.
2. 위 "페이지 구성"에 맞춰 `controllers/{파일명}.html`을 작성(또는 기존 파일 복사 후 수정)합니다.
3. DTO/애노테이션에 설명이 없는 필드는 추정해서 채우지 말고 필드명만 적거나 `⚠ 미확인`으로 표시합니다.
4. `index.html`의 해당 서비스 섹션(`<ul class="toc-tree">`)에 leaf 링크를 추가/수정하고, 컨트롤러 개수 문구를 갱신합니다.
5. 로컬 서버로 목차 → 상세 페이지 이동, breadcrumb 복귀가 정상인지 확인합니다.

## 체크리스트 (PR 올리기 전)

- [ ] 각 엔드포인트의 verb/path 개수가 실제 컨트롤러의 매핑 애노테이션 개수와 일치하는가 (누락 없음)
- [ ] Request/Response 필드의 필수 여부가 DTO의 null 허용/기본값과 일치하는가
- [ ] 확인 안 된 설명은 추정 없이 "⚠ 미확인"으로 표기했는가
- [ ] `index.html`의 컨트롤러 개수·링크가 최신 상태인가
- [ ] 로컬 서버로 목차 ↔ 상세 페이지 이동이 정상 동작하는가
