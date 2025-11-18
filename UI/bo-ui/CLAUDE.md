# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview
Bo-ui는 GCgenome AILIS 헬스케어 시스템의 백오피스 관리자 웹 애플리케이션입니다. React 18 + TypeScript + Vite 기반으로 구축되었으며, PrimeReact UI 컴포넌트와 Tailwind CSS를 사용합니다.

## Development Commands

### Build & Development
```bash
# 개발 서버 시작 (http://127.0.0.1:3000)
npm start

# 프로덕션 빌드
npm run build

# 빌드 미리보기
npm run preview

# 린트 검사
npm run lint
```

### TypeScript 컴파일 확인
```bash
# TypeScript 컴파일러 체크
npx tsc --noEmit
```

## Core Architecture

### 1. 라우팅 구조
- **Multi-Layout System**: 3개의 독립적인 레이아웃
  - `LayoutDefault`: 메인 관리 페이지 (인증 필요)
  - `LayoutAccount`: 로그인/계정 관련 페이지
  - `LayoutLanding`: 랜딩/공개 페이지
- **Router 파일 분리**: `router-page.tsx`, `router-account.tsx`, `router-landing.tsx`
- **Lazy Loading**: React.lazy()를 통한 컴포넌트 지연 로딩

### 2. 상태 관리 (Zustand)
주요 글로벌 스토어:
- `useThemeStore`: 테마 설정 (localStorage 영구 저장)
- `useAuthUserStore`: 인증된 사용자 정보 및 권한
- `useGlobalStore`: 전역 애플리케이션 상태
- `useTempDataStore`: 임시 데이터 저장
- `usePageHistoryStore`: 페이지 이력 관리
- `useCommonCodeStore`: 공통 코드 관리
- `useSystemCodeStore`: 시스템 코드 관리
- `useBusinessCodeDetailStore`: 사업코드 상세 관리
- `useMenuStore`: 메뉴 상태 관리
- `useNoticeStore`: 공지사항 상태 관리

### 3. API 통신 패턴
**기본 HTTP 클라이언트**:
- Axios 기반 `useApi` 훅
- BigInt JSON 파싱 지원
- 자동 인증/권한 처리 (401 → 로그인 리디렉션, 403 → 권한 오류)
- qs 라이브러리를 통한 파라미터 직렬화

**SWR 통합**:
- `useSWRApi` 훅으로 캐싱 및 실시간 데이터 동기화
- 자동 재시도 및 백그라운드 갱신

### 4. 컴포넌트 구조
```
src/
├── components/shared/          # 재사용 가능한 공통 컴포넌트
│   ├── form/                  # 폼 관련 컴포넌트 (FormInput, FormSelect 등)
│   ├── button/                # 버튼 컴포넌트 (FormBtns, SearchFormBtns 등)
│   ├── layout/                # 레이아웃 컴포넌트 (PageTitle, PageContent 등)
│   ├── dialog/                # 다이얼로그 컴포넌트
│   ├── datatable/             # PrimeReact DataTable 커스텀 에디터
│   └── icons/                 # 커스텀 아이콘 컴포넌트
├── pages/                     # 페이지 컴포넌트
├── hooks/                     # 커스텀 훅
│   ├── shared/                # 공통 훅 (useApi, useDialog, useDevice 등)
│   └── system/                # 시스템별 비즈니스 로직 훅
└── layouts/                   # 레이아웃 컴포넌트
```

### 5. 스타일링 시스템
- **Tailwind CSS**: 유틸리티 퍼스트 CSS 프레임워크
- **CSS 변수 기반 테마**: `--color-*` 변수를 통한 동적 테마 변경
- **SCSS 모듈**: 폰트, 플러그인 스타일 모듈화
- **PrimeReact 테마 커스터마이징**: `primereact.custom.theme.ts`

### 6. 파일 경로 별칭 (Path Aliases)
```typescript
"@/*": ["*"]                    // src/ 루트
"@components/*": ["components/*"]
"@pages/*": ["pages/*"]
"@hooks/*": ["hooks/*"]
"@utils/*": ["utils/*"]
"@store/*": ["store/*"]
"@assets/*": ["assets/*"]
"@enums/*": ["core/enums/*"]
"@router/*": ["router/*"]
```

**중요**: TypeScript (`tsconfig.json`)와 Vite (`vite.config.ts`) 모두에 동일한 alias 설정 필요

## Key Development Patterns

### 1. 인증 및 권한 관리
- `useAuthorization` 훅으로 중앙화된 인증 로직
- 페이지 이동 시 자동 권한 검사 (`App.tsx`)
- 권한별 UI 접근 제어 (`hasUserMngAuth`, `hasSysMngAuth`)

### 2. 다이얼로그 시스템
- `DialogComponentList`: 전역 다이얼로그 컨테이너
- `useDialog` 훅으로 다이얼로그 상태 관리
- 각 도메인별 상세 다이얼로그 컴포넌트

### 3. 마스터-디테일 패턴
- `useMasterDetailView` 훅으로 목록-상세 뷰 관리
- `usePageManagement` 훅으로 페이지 상태 관리
- `usePathParamPagination` 훅으로 URL 기반 페이지네이션

### 4. 폼 관리
- Formik + Yup 기반 폼 검증
- 재사용 가능한 폼 컴포넌트 (`FormInput`, `FormSelect`, `FormDate` 등)
- `useSearchForm` 훅으로 검색 폼 상태 관리

### 5. 편집 가능한 DataTable 패턴 (ModifiedRows 기반)

**참고 파일**: `TabCustomerSales.tsx`, `useTabCustomerSales.tsx`, `TabCustomerAdd.tsx`, `useTabCustomerAdd.ts`

이 패턴은 테이블 내에서 직접 데이터를 편집하고 일괄 저장하는 방식입니다. Formik을 사용하지 않고 DataTable의 인라인 에디터를 활용합니다.

#### 5.1. 기본 구조

**Hook 파일 구성**:
```typescript
// Row 인터페이스 정의 (필수: _uiKey 포함)
export interface [Domain]Row extends Partial<[Domain]Response> {
  _uiKey: string
  custMstId: string
  custCd: string
}

// 서버에서 자동 생성되는 필드 정의
const SERVER_FIELDS = [
  'creator',
  'createDtime',
  'updater',
  'updateDtime',
] as const

// omit 헬퍼 함수
const omit = <T extends object, K extends keyof T>(
  obj: T,
  keys: readonly K[]
) =>
  Object.fromEntries(
    Object.entries(obj).filter(([k]) => !keys.includes(k as K))
  ) as Omit<T, K>
```

#### 5.2. 데이터 fetch 시 _uiKey 추가
```typescript
const fetchData = useCallback(async () => {
  const response = await service.getList(custMstId, pageParams)
  const rows: [Domain]Row[] = response.data.content.map(item => ({
    ...item,
    _uiKey: String(item.[idField]), // 고유 키 생성
    custMstId,
    custCd,
  }))
  setDataList(rows)
}, [custMstId, custCd])
```

#### 5.3. 신규 행 추가
```typescript
const handleNewRow = useCallback(() => {
  const tempId = -(Date.now()) // 임시 음수 ID
  const newRow: [Domain]Row = {
    [idField]: tempId,
    _uiKey: String(tempId),
    custMstId,
    custCd,
    // ... 기타 필드는 빈 문자열 또는 기본값
    creator: '',      // editorType 없으면 자동 read-only
    createDtime: '',  // editorType 없으면 자동 read-only
  }
  setDataList(prev => [newRow, ...prev]) // 최상단에 추가
}, [custMstId, custCd])
```

#### 5.4. ModifiedRows 기반 저장
```typescript
const handleSave = useCallback(
  async (modified?: ModifiedRows) => {
    if (!modified) return
    const { createdRows, updatedRows } = modified

    const creates = createdRows.map(r => {
      const row = r as [Domain]Row
      const cleaned = omit(row as any, SERVER_FIELDS)
      const command: [Domain]Command = {
        ...(cleaned as any),
        custMstId,
        custCd,
      }
      return service.create(command)
    })

    const updates = updatedRows.map(r => {
      const row = r as [Domain]Row
      const cleaned = omit(row as any, SERVER_FIELDS)
      const command: [Domain]Command = {
        ...(cleaned as any),
        custMstId,
        custCd,
      }
      return service.update(row.[idField], command)
    })

    await Promise.all([...creates, ...updates])
    await fetchData()
    alert('저장되었습니다.')
  },
  [custMstId, custCd, fetchData]
)
```

#### 5.5. 컬럼 정의 패턴

**읽기 전용 컬럼** (editorType 명시 안 함):
```typescript
{
  header: '등록자',
  field: 'creator',
  style: { width: '120px' },
  // editorType 없음 → 자동 read-only
}
```

**편집 가능한 Input 컬럼**:
```typescript
{
  header: '특이사항',
  field: 'spnote',
  editorType: 'input',
}
```

**편집 가능한 Select 컬럼 (코드명 표시)**:
```typescript
{
  header: '특이사항유형',
  field: 'spnoteDivCd',
  editorType: 'select',
  editorOptions: codeOptions, // { txt: '명칭', val: '코드' } 형식
  body: (row: any) =>
    codeOptions.find(o => o.val === row.spnoteDivCd)?.txt ??
    row.spnoteDivCd ??
    '',
}
```

#### 5.6. ApiDataTable 설정
```typescript
<ApiDataTable
  apiData={dataSource}
  buttonType={'datatable'}  // 필수: ModifiedRows 처리 활성화
  columns={columns}
  dataKey='_uiKey'          // 필수: 임시 행 추적용
  selectionMode='checkbox'
  title='제목'
  topBtns={[
    { key: 'add', txt: '+ 추가', action: handleNewRow },
    { key: 'del', action: handleDelete },
    { key: 'save', action: handleSave }, // ModifiedRows 자동 전달됨
  ]}
  isHideTotal
  scrollable
/>
```

#### 5.7. 시스템 코드 사용
```typescript
// Hook에서
const { isLoaded, useCodeOptions } = useSystemCode(['SNDV'])
const isReady = useMemo(() => isLoaded('SNDV'), [isLoaded])
const codeOptions = useCodeOptions('SNDV') // { txt, val } 형식으로 반환
```

#### 5.8. 주요 규칙
- **_uiKey 필수**: 신규 행과 기존 행을 구분하기 위해 모든 행에 _uiKey 추가
- **buttonType='datatable'**: ModifiedRows를 save 핸들러에 자동 전달
- **SERVER_FIELDS omit**: 서버 생성 필드는 저장 시 제외
- **임시 ID는 음수**: `-(Date.now())`으로 생성, 서버에서 실제 ID 부여
- **신규 행은 최상단**: `[newRow, ...prev]` 패턴 사용
- **코드 표시**: `body` 속성으로 코드값 대신 코드명 표시

## Environment Variables
```bash
VITE_BO_GW_API_URL           # 백엔드 API Gateway URL (기본값: http://localhost:8001)
VITE_SESSION_WARNING_TIME    # 세션 경고 시간 (초 단위, 기본값: 7200)
```

## Key Dependencies
- **React Router Dom v6**: 라우팅 (Future flags 활성화)
- **PrimeReact v10**: UI 컴포넌트 라이브러리
- **Zustand v5**: 상태 관리
- **SWR v2**: 데이터 페칭 및 캐싱
- **Axios**: HTTP 클라이언트
- **Formik + Yup**: 폼 관리 및 검증
- **json-bigint**: BigInt JSON 파싱 지원

## Code Style & Formatting

### ESLint 규칙
- **Airbnb + TypeScript** 설정 기반
- **JSX Props 정렬**: `react/jsx-sort-props` 활성화 (callbacks last, shorthand last)
- 주요 비활성화 규칙: `no-console`, `@typescript-eslint/no-explicit-any`, `import/prefer-default-export`

### Prettier 설정
- **Single Quotes**: JavaScript/TypeScript에서 작은따옴표 사용
- **No Semicolons**: 세미콜론 미사용
- **Tab Width**: 2 spaces
- **Print Width**: 80 characters
- **Import 정렬**: React → MUI → Components → Utils → Styles → PrimeReact → Assets → Relative
- **Tailwind 자동 정렬**: `prettier-plugin-tailwindcss` 활성화

## Development Notes
- TypeScript strict 모드 활성화
- 컴포넌트는 기본적으로 함수형 컴포넌트 사용
- 모든 새로운 페이지는 lazy loading 적용 권장
- API 호출 시 `useApi` (단일 요청) 또는 `useSWRApi` (캐싱 필요) 선택
- 다이얼로그 추가 시 `DialogComponentList`에 컴포넌트 등록 필수

## Additional Documentation
상세한 개발 가이드는 `docs/` 디렉토리 참조:
- `docs/hook-guide.md`: 커스텀 훅 사용 가이드
- `docs/component-guide.md`: 공통 컴포넌트 사용법
- `docs/development-guide.md`: 개발 가이드라인
- `docs/Master-Detail-Hooks-Guide.md`: 마스터-디테일 패턴 구현
- `docs/useApi-vs-SWR-comparison.md`: API 훅 비교
- `docs/PrimeReact_DataTable_가이드.md`: DataTable 사용법