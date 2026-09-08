# Bo-ui 문서

bo-ui 프로젝트의 개발 가이드 문서입니다.

## 📚 문서 목록

### 🎯 메인 가이드 (필수)

#### 1. [개발 가이드](./development-guide.md)
프로젝트 전체 개발 가이드입니다.

**포함 내용**:
- 프로젝트 개요 및 기술 스택
- 프로젝트 구조 및 파일 경로 별칭
- 페이지 개발 패턴 (목록, 상세, Master-Detail)
- 상태 관리 (Zustand)
- API 통신 (useApi, useSWRApi)
- 라우팅 및 스타일링
- 개발 규칙 및 Best Practices
- 새로운 페이지 추가 예제
- 트러블슈팅

#### 2. [컴포넌트 가이드](./component-guide.md)
재사용 가능한 공통 컴포넌트 사용법입니다.

**포함 내용**:
- 레이아웃 컴포넌트 (PageTitle, PageContent 등)
- 폼 컴포넌트 (FormInput, FormSelect, FormDate 등)
- 버튼 컴포넌트 (SearchFormBtns, FormBtns 등)
- 데이터 테이블 (ApiDataTableSWR, ApiDataTable)
- 트리 컴포넌트 (ApiTreeV2)
- 다이얼로그 컴포넌트
- 복합 컴포넌트 (FormUserSearch, FormAddress 등)
- 아이콘 컴포넌트
- 컴포넌트 개발 규칙

#### 3. [훅 가이드](./hook-guide.md)
커스텀 훅 사용법 및 개발 가이드입니다.

**포함 내용**:
- API 훅 (useApi, useSWRApi)
- 페이지 관리 훅 (usePageManagement)
- 폼 관리 훅 (useSearchForm)
- 다이얼로그 훅 (useDialog)
- 인증 및 권한 훅 (useAuthorization)
- UI 상태 훅 (useLnb, useDrawer, useDevice)
- 패턴별 훅 (useMasterDetailView)
- 커스텀 훅 개발 가이드
- Best Practices

---

### 🧩 UI 컴포넌트 상세 가이드

#### 4. [PrimeReact DataTable 가이드](./PrimeReact_DataTable_가이드.md)
PrimeReact DataTable 컴포넌트 완전 가이드입니다.

**포함 내용**:
- DataTable 기본 구조
- 페이징, 정렬, 필터링
- 실시간 편집 (Cell Edit, Row Edit)
- 선택 모드 및 이벤트 핸들링
- 성능 최적화 기법

#### 5. [FormAutoInput 가이드](./FormAutoInput-Guide.md)
API 기반 자동완성 입력 컴포넌트 가이드입니다.

**포함 내용**:
- 기본 사용법
- API 연동 방법
- 커스텀 표시 형식 (itemTemplate)
- Formik 통합
- 실전 예제

#### 6. [FormDlgSearch 사용 예제](./FormDlgSearch-Usage-Examples.md)
범용 다이얼로그 검색 컴포넌트 마이그레이션 가이드입니다.

**포함 내용**:
- 기존 컴포넌트 마이그레이션 방법
- DialogType 설정
- 다양한 사용 예제

---

### 🔧 훅 & 패턴 상세 가이드

#### 7. [usePageManagement & useSearchForm 가이드](./usePageManagement-useSearchForm.md)
페이지 관리 및 검색 폼 패턴 가이드입니다.

**포함 내용**:
- usePageManagement 동작 원리
- useSearchForm 사용법
- 페이지 히스토리 관리
- 검색 상태 관리 Best Practices

---

### 📦 파일 업로드 시스템

#### 8. [파일 업로드 완전 가이드](./FileUpload-Complete-Guide.md) ⭐ 권장
파일 업로드 시스템의 가장 완전한 가이드입니다.

**포함 내용**:
- 시스템 개요 및 아키텍처
- 기존 파일 통합 방식
- Zustand 기반 상태 관리
- 단계별 구현 가이드
- 실제 코드 예제 (공지사항 기반)
- API 레퍼런스
- 트러블슈팅

#### 9. [파일 첨부 시스템 가이드](./FileUploadSystem-Guide.md)
파일 첨부 시스템의 설계 철학과 아키텍처 중심 가이드입니다.

**포함 내용**:
- 설계 철학 (지연 업로드, 트랜잭션 일관성)
- 전체 구조도
- NoticeDetail 실전 예제

#### 10. [useFileUpload 훅 사용 가이드](./useFileUpload.example.md)
파일 업로드 훅 API 레퍼런스입니다.

**포함 내용**:
- useFileUpload 기본 사용법
- useMultiFileUpload 사용법
- 검증 및 에러 처리
- 실전 예제

#### 11. [파일 첨부 시스템 구현 분석](./파일첨부시스템구현분석.md)
파일 첨부 시스템 기술 분석 문서입니다.

**포함 내용**:
- 아키텍처 구조
- 핵심 데이터 구조
- 코드 흐름 분석
- 컴포넌트 간 상호작용

> **💡 Tip**: 파일 업로드 시스템을 처음 사용한다면 **[파일 업로드 완전 가이드](./FileUpload-Complete-Guide.md)**를 먼저 읽으세요.

---

### 🏗️ 시스템 분석 문서

#### 12. [업무별 코드 관리 시스템 분석](./업무별코드관리시스템분석.md)
메타데이터 기반 동적 테이블 생성 시스템 분석 문서입니다.

**포함 내용**:
- 시스템 아키텍처
- 데이터 흐름 분석
- 동적 검색 폼 및 테이블 생성
- confVal 기반 메타데이터 관리
- 실전 구현 가이드

---

### 🚀 성능 최적화 & 문제 해결

#### 13. [React 렌더링 완벽 가이드](./react-rendering-guide.md)
React 렌더링 원리와 성능 최적화 기법입니다.

**포함 내용**:
- 가상 DOM (Virtual DOM)
- React 렌더링 과정
- 컴포넌트 생명주기
- 리렌더링 트리거 조건
- 성능 최적화 기법 (React.memo, useMemo, useCallback)
- 실제 사례와 안티패턴

#### 14. [Zustand Persist 이슈 해결](./zustand-persist-issue-resolution.md)
Zustand localStorage 저장 문제 해결 과정 기록입니다.

**포함 내용**:
- 문제 발생 및 증상
- 디버깅 과정
- 근본 원인 분석
- 해결 방법
- 교훈 및 Best Practices

---

## 🚀 빠른 시작

### 새로운 목록 페이지 개발
1. **페이지 컴포넌트 생성** (`pages/system/Role.tsx`)
2. **비즈니스 로직 훅 생성** (`hooks/system/role/useRoleManagement.ts`)
3. **라우터 추가** (`router/router-page.tsx`)
4. **API 서비스 추가** (`core/services/system.service.ts`)

자세한 내용은 [개발 가이드 - 새로운 페이지 추가하기](./development-guide.md#예제-새로운-페이지-추가하기) 참고

### Master-Detail 패턴 구현
1. **비즈니스 로직 훅에서 `useMasterDetailView` 사용**
2. **마스터 트리/목록과 디테일 테이블 구성**
3. **핸들러 연결**

자세한 내용은 [개발 가이드 - Master-Detail 패턴](./development-guide.md#3-master-detail-패턴-트리-목록) 참고

---

## 📂 프로젝트 구조

```
bo-ui/
├── src/
│   ├── components/          # 컴포넌트
│   │   ├── shared/         # 공통 재사용 컴포넌트
│   │   │   ├── form/       # 폼 관련 컴포넌트
│   │   │   ├── button/     # 버튼 컴포넌트
│   │   │   ├── layout/     # 레이아웃 컴포넌트
│   │   │   ├── dialog/     # 다이얼로그 컴포넌트
│   │   │   ├── datatable/  # 데이터 테이블
│   │   │   ├── tree/       # 트리 컴포넌트
│   │   │   ├── group/      # 복합 컴포넌트
│   │   │   ├── icons/      # 커스텀 아이콘
│   │   │   └── noti/       # 알림 컴포넌트
│   │   └── system/         # 시스템 전용 컴포넌트
│   ├── pages/              # 페이지 컴포넌트
│   │   ├── common/         # 공통 페이지
│   │   ├── dashboard/      # 대시보드
│   │   ├── system/         # 시스템 관리
│   │   ├── customer/       # 고객 관리
│   │   ├── login/          # 로그인
│   │   ├── temp/           # 임시 페이지
│   │   └── tst/            # 테스트 페이지
│   ├── hooks/              # 커스텀 훅
│   │   ├── shared/         # 공통 훅
│   │   ├── system/         # 시스템 관리 훅
│   │   ├── common/         # 공통 도메인 훅
│   │   ├── customer/       # 고객 관리 훅
│   │   └── tst/            # 테스트 훅
│   ├── layouts/            # 레이아웃
│   │   ├── Default.tsx     # 메인 관리 레이아웃
│   │   ├── Account.tsx     # 계정 레이아웃
│   │   └── Landing.tsx     # 랜딩 레이아웃
│   ├── router/             # 라우터 설정
│   │   ├── router-page.tsx
│   │   ├── router-account.tsx
│   │   └── router-landing.tsx
│   ├── store/              # Zustand 스토어
│   ├── core/               # 핵심 로직
│   │   ├── dto/           # DTO 타입
│   │   ├── enums/         # Enum
│   │   └── services/      # API 서비스
│   ├── utils/             # 유틸리티
│   └── assets/            # 정적 리소스
│       ├── fonts/
│       ├── images/
│       └── scss/
└── docs/                   # 문서 (현재 위치)
```

---

## 🛠 개발 명령어

```bash
# 개발 서버 시작
npm start

# 프로덕션 빌드
npm run build

# 린트 검사
npm run lint

# TypeScript 컴파일 체크
npx tsc --noEmit
```

---

## 📌 핵심 개념

### 관심사의 분리
- **페이지 컴포넌트**: UI 렌더링만 담당
- **비즈니스 로직 훅**: 상태 관리, 이벤트 핸들러, API 호출

### 재사용성
- 공통 컴포넌트 (`components/shared/`)
- 공통 훅 (`hooks/shared/`)
- 타입 및 인터페이스 공유 (`core/dto/`)

### 타입 안정성
- TypeScript strict 모드
- Props 타입 명시
- API 응답 타입 정의

---

## 🔗 관련 리소스

- [PrimeReact 공식 문서](https://primereact.org/)
- [Tailwind CSS 문서](https://tailwindcss.com/docs)
- [SWR 문서](https://swr.vercel.app/)
- [Zustand 문서](https://zustand-demo.pmnd.rs/)
- [React Router v6 문서](https://reactrouter.com/)

---

## 📝 문서 업데이트

문서에 누락된 내용이나 오류가 있다면 아래 항목을 업데이트해 주세요:

1. 새로운 컴포넌트 추가 시 → `component-guide.md`
2. 새로운 훅 추가 시 → `hook-guide.md`
3. 새로운 패턴/규칙 추가 시 → `development-guide.md`

---

**문서 버전**: 2.0
**최종 수정일**: 2024-12-26

---

## 📊 문서 현황

**총 문서 수**: 15개 (README 포함 16개)
**총 라인 수**: 약 10,861 라인
**주요 카테고리**:
- 메인 가이드 (3개)
- UI 컴포넌트 (3개)
- 훅 & 패턴 (1개)
- 파일 업로드 (4개)
- 시스템 분석 (1개)
- 성능 최적화 (2개)

> **💡 Note**: 파일 업로드 관련 문서는 현재 4개가 있으며, 일부 내용이 중복됩니다. 상세한 분석은 [문서정리보고서.md](./문서정리보고서.md)를 참조하세요.