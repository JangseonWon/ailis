# Bo-ui 문서

bo-ui 프로젝트의 개발 가이드 문서입니다.

## 📚 문서 목록

### 1. [개발 가이드](./development-guide.md)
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

### 2. [컴포넌트 가이드](./component-guide.md)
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

### 3. [훅 가이드](./hook-guide.md)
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
│   ├── components/shared/    # 공통 재사용 컴포넌트
│   ├── pages/                # 페이지 컴포넌트
│   ├── hooks/                # 커스텀 훅
│   │   ├── shared/          # 공통 훅
│   │   └── system/          # 시스템별 훅
│   ├── layouts/             # 레이아웃
│   ├── router/              # 라우터 설정
│   ├── store/               # Zustand 스토어
│   ├── core/                # 핵심 로직
│   │   ├── dto/            # DTO 타입
│   │   ├── enums/          # Enum
│   │   └── services/       # API 서비스
│   └── utils/               # 유틸리티
└── docs/                    # 문서 (현재 위치)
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

**문서 버전**: 1.0
**최종 수정일**: 2025-10-02
**작성자**: Claude Code