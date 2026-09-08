# Bo-ui 개발 가이드

## 목차
1. [프로젝트 개요](#프로젝트-개요)
2. [프로젝트 구조](#프로젝트-구조)
3. [페이지 개발 패턴](#페이지-개발-패턴)
4. [주요 컴포넌트 가이드](#주요-컴포넌트-가이드)
5. [커스텀 훅 사용법](#커스텀-훅-사용법)
6. [상태 관리](#상태-관리)
7. [API 통신](#api-통신)
8. [라우팅](#라우팅)
9. [스타일링](#스타일링)
10. [개발 규칙](#개발-규칙)

---

## 프로젝트 개요

Bo-ui는 GCgenome AILIS 헬스케어 시스템의 백오피스 관리자 웹 애플리케이션입니다.

### 기술 스택
- **프레임워크**: React 18.2.0 + TypeScript 4.9.5
- **빌드 도구**: Vite 4.5.14
- **UI 라이브러리**: PrimeReact 10.9.7
- **스타일**: Tailwind CSS 3.4.17
- **상태 관리**: Zustand 5.0.8
- **데이터 페칭**: SWR 2.3.6 + Axios 1.12.2
- **폼 관리**: Formik 2.4.6 + Yup 1.7.1

### 개발 명령어
```bash
# 개발 서버 시작 (http://127.0.0.1:3000)
npm start

# 프로덕션 빌드
npm run build

# 린트 검사
npm run lint

# TypeScript 컴파일 체크
npx tsc --noEmit
```

---

## 프로젝트 구조

```
bo-ui/
├── src/
│   ├── components/          # 컴포넌트
│   │   ├── shared/         # 공통 재사용 컴포넌트
│   │   │   ├── form/       # 폼 관련 (FormInput, FormSelect 등)
│   │   │   ├── button/     # 버튼 (FormBtns, SearchFormBtns 등)
│   │   │   ├── layout/     # 레이아웃 (PageTitle, PageContent 등)
│   │   │   ├── dialog/     # 다이얼로그
│   │   │   ├── datatable/  # DataTable 관련
│   │   │   ├── tree/       # 트리 컴포넌트
│   │   │   ├── group/      # 복합 컴포넌트 그룹
│   │   │   ├── icons/      # 커스텀 아이콘
│   │   │   └── noti/       # 알림 컴포넌트
│   │   └── system/         # 시스템 전용 컴포넌트
│   ├── pages/              # 페이지 컴포넌트
│   │   ├── common/         # 공통 페이지 (404, Notice 등)
│   │   ├── dashboard/      # 대시보드
│   │   ├── system/         # 시스템 관리 페이지
│   │   ├── customer/       # 고객 관리 페이지
│   │   ├── login/          # 로그인 페이지
│   │   ├── temp/           # 임시 페이지
│   │   └── tst/            # 테스트 페이지
│   ├── hooks/              # 커스텀 훅
│   │   ├── shared/         # 공통 훅
│   │   │   ├── api/        # API 관련 훅 (useApi, useSWRApi)
│   │   │   ├── useDialog.ts
│   │   │   ├── usePageManagement.ts
│   │   │   ├── useSearchForm.ts
│   │   │   ├── useMasterDetailView.ts
│   │   │   ├── useAuthorization.ts
│   │   │   ├── useBusinessCode.ts
│   │   │   ├── useSystemCode.ts
│   │   │   ├── useReferenceData.ts
│   │   │   ├── useFileUpload.ts
│   │   │   ├── useDevice.ts
│   │   │   ├── useLnb.ts
│   │   │   └── useDrawer.ts
│   │   ├── system/         # 시스템별 비즈니스 로직 훅
│   │   ├── common/         # 공통 도메인 훅
│   │   ├── customer/       # 고객 관리 훅
│   │   └── tst/            # 테스트 훅
│   ├── layouts/            # 레이아웃
│   │   ├── Default.tsx     # 메인 관리 페이지 레이아웃
│   │   ├── Account.tsx     # 로그인/계정 레이아웃
│   │   └── Landing.tsx     # 랜딩 페이지 레이아웃
│   ├── router/             # 라우터 설정
│   │   ├── router-page.tsx
│   │   ├── router-account.tsx
│   │   └── router-landing.tsx
│   ├── store/              # Zustand 스토어
│   │   ├── useThemeStore.ts
│   │   ├── useAuthUserStore.ts
│   │   ├── useGlobalStore.ts
│   │   ├── usePageHistoryStore.ts
│   │   ├── useCommonCodeStore.ts
│   │   ├── useSystemCodeStore.ts
│   │   ├── useBusinessCodeDetailStore.ts
│   │   ├── useMenuStore.ts
│   │   └── useNoticeStore.ts
│   ├── core/               # 핵심 로직
│   │   ├── dto/            # DTO 타입 정의
│   │   ├── enums/          # Enum 정의
│   │   └── services/       # API 서비스
│   ├── utils/              # 유틸리티
│   │   └── shared/         # 공통 유틸리티
│   └── assets/             # 정적 리소스
│       ├── fonts/
│       ├── images/
│       └── scss/
└── docs/                   # 문서
```

### 파일 경로 별칭 (Path Aliases)
```typescript
"@/*"           → src/
"@components/*" → src/components/
"@pages/*"      → src/pages/
"@hooks/*"      → src/hooks/
"@utils/*"      → src/utils/
"@store/*"      → src/store/
"@assets/*"     → src/assets/
"@enums/*"      → src/core/enums/
```

---

## 페이지 개발 패턴

### 1. 기본 페이지 구조

bo-ui의 페이지는 **관심사의 분리** 원칙에 따라 **페이지 컴포넌트**와 **비즈니스 로직 훅**으로 구성됩니다.

#### 페이지 컴포넌트 (`pages/`)
- UI 렌더링만 담당
- 비즈니스 로직은 커스텀 훅에 위임
- PrimeReact와 공통 컴포넌트로 구성

#### 비즈니스 로직 훅 (`hooks/`)
- 상태 관리, 이벤트 핸들러, API 호출 로직
- 테이블 컬럼 정의, 버튼 정의 등
- 페이지별 전용 훅 (예: `useUserManagement.ts`)

### 2. 목록(List) 페이지 패턴

**예제**: `pages/system/User.tsx` + `hooks/system/user/useUserManagement.ts`

#### 페이지 컴포넌트
```tsx
// pages/system/User.tsx
import { ApiDataTableSWR, PageTitle, PageContent } from '@components/index'
import { useUserManagement } from '@hooks/system/user/useUserManagement'

function Page() {
  const {
    pageTitle,
    searchParam,
    values,
    searchTypeOptions,
    dtColumns,
    topBtns,
    handleChange,
    handleSearchTypeChange,
    handleNavigateToDetail,
    handleInitializeSearch,
    submitForm,
  } = useUserManagement()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        {/* 검색 폼 */}
        <Form>
          <FormRow>
            <FormField label='검색어'>
              <FormSelect
                name='searchType'
                options={searchTypeOptions}
                value={searchTypeOptions.find(o => o.name === values.searchType)}
                onChange={handleSearchTypeChange}
              />
              <FormInput
                name='keyword'
                placeholder='검색어를 입력하세요'
                value={values.keyword}
                onChange={handleChange}
              />
            </FormField>
          </FormRow>
        </Form>

        <SearchFormBtns
          initialize={handleInitializeSearch}
          submitForm={submitForm}
        />

        {/* 데이터 테이블 */}
        <ApiDataTableSWR
          api={systemService.getUserList}
          columns={dtColumns}
          dataKey='userId'
          params={searchParam}
          topBtns={topBtns}
          isPaginator
          scrollable
          onSelectionChange={handleNavigateToDetail}
        />
      </PageContent>
    </>
  )
}
```

#### 비즈니스 로직 훅
```tsx
// hooks/system/user/useUserManagement.ts
export const useUserManagement = () => {
  const { pageTitle } = usePageManagement('사용자 관리')
  const navigate = useNavigate()

  // 검색 폼 관리
  const { searchParam, values, handleChange, setValues, submitForm } =
    useSearchForm(initialSearchValues, searchValues => {
      console.log('검색 조건:', searchValues)
    })

  // 검색 타입 옵션
  const searchTypeOptions = useMemo(() => [
    { name: SearchType.ALL, code: '전체' },
    { name: SearchType.USER_NAME, code: '사용자명' },
  ], [])

  // 테이블 컬럼 정의
  const dtColumns: EditorColumnProps[] = useMemo(() => [
    { header: 'NO', style: { width: '40px' }, body: cstmClmnRowIndex },
    { header: '사용자 아이디', field: 'userId', style: { width: '150px' } },
    { header: '사용자명', field: 'userNm', style: { width: '150px' } },
    // ...
  ], [])

  // 핸들러들
  const handleNavigateToDetail = useCallback(() => {
    navigate(`/system/UserDetail`)
  }, [])

  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
  }, [setValues])

  // 테이블 상단 버튼
  const topBtns: FormBtn[] = useMemo(() => [
    { key: 'add', action: handleNavigateToDetail },
  ], [handleNavigateToDetail])

  return {
    pageTitle,
    searchParam,
    values,
    searchTypeOptions,
    dtColumns,
    topBtns,
    handleChange,
    handleSearchTypeChange,
    handleNavigateToDetail,
    handleInitializeSearch,
    submitForm,
  }
}
```

## 주요 컴포넌트 가이드

### 1. 레이아웃 컴포넌트

#### PageTitle
페이지 상단 타이틀 영역
```tsx
<PageTitle pageTitle="사용자 관리" />
```

#### PageContent
페이지 본문 컨테이너
```tsx
<PageContent type='list'>  {/* 'list' | 'detail' */}
  {/* 페이지 콘텐츠 */}
</PageContent>
```

### 2. 폼 컴포넌트

#### Form, FormRow, FormField
폼 구조 컴포넌트
```tsx
<Form>
  <FormRow>
    <FormField label='검색어' required>
      {/* 입력 필드들 */}
    </FormField>
  </FormRow>
</Form>
```

#### FormInput
기본 입력 필드 (PrimeReact InputText 래퍼)
```tsx
<FormInput
  name='keyword'
  placeholder='검색어를 입력하세요'
  value={values.keyword}
  onChange={handleChange}
/>
```

#### FormSelect
드롭다운 선택 (PrimeReact Dropdown 래퍼)
```tsx
<FormSelect
  name='searchType'
  options={searchTypeOptions}
  value={searchTypeOptions.find(o => o.name === values.searchType)}
  onChange={handleSelectChange}
/>
```

#### FormDate
날짜 선택 (PrimeReact Calendar 래퍼)
```tsx
<FormDate
  name='startDate'
  value={values.startDate}
  onChange={handleChange}
/>
```

### 3. 버튼 컴포넌트

#### SearchFormBtns
검색 폼 버튼 (초기화 + 조회)
```tsx
<SearchFormBtns
  initialize={handleInitializeSearch}
  submitForm={submitForm}
/>
```

#### FormBtns
일반 폼 버튼 (취소 + 저장/수정)
```tsx
<FormBtns
  cancel={handleCancel}
  submit={handleSubmit}
  btnText='저장'  // 또는 '수정'
/>
```

#### PageFormBtns
페이지 하단 버튼 (목록 + 저장/수정 + 삭제)
```tsx
<PageFormBtns
  list={handleGoToList}
  submit={handleSubmit}
  delete={handleDelete}
  btnText='저장'
/>
```

### 4. 데이터 테이블 컴포넌트

#### ApiDataTableSWR
SWR 기반 자동 데이터 페칭 테이블
```tsx
<ApiDataTableSWR
  api={systemService.getUserList}
  columns={dtColumns}
  dataKey='userId'
  params={searchParam}
  selectionMode='single'
  topBtns={topBtns}
  isPaginator
  scrollable
  onSelectionChange={handleRowSelect}
/>
```

**주요 Props**:
- `api`: 데이터 조회 API 함수
- `columns`: 컬럼 정의 배열
- `dataKey`: 행 고유 키
- `params`: API 파라미터 (변경 시 자동 재조회)
- `topBtns`: 테이블 상단 버튼 배열
- `isPaginator`: 페이지네이션 활성화
- `onSelectionChange`: 행 선택 이벤트

#### ApiDataTable
일반 Axios 기반 데이터 테이블
```tsx
<ApiDataTable
  api={systemService.getUserList}
  columns={dtColumns}
  dataKey='userId'
  params={searchParam}
  selectionMode='single'
  topBtns={topBtns}
  isPaginator
  scrollable
  onSelectionChange={handleRowSelect}
  emptyMessage={customEmptyMessage()}
/>
```

**주요 Props**:
- `api`: 데이터 조회 API 함수
- `columns`: 컬럼 정의 배열
- `dataKey`: 행 고유 키
- `params`: API 파라미터 (변경 시 자동 재조회)
- `topBtns`: 테이블 상단 버튼 배열
- `isPaginator`: 페이지네이션 활성화
- `onSelectionChange`: 행 선택 이벤트

### 5. 트리 컴포넌트

#### ApiTreeV2
API 기반 트리 컴포넌트
```tsx
<ApiTreeV2
  api={systemService.getDepartmentTree}
  onSuccess={handleTreeLoaded}
  onNodeClick={handleNodeSelect}
  selectedNodeKey={selectedNode?.key}
/>
```

### 6. 다이얼로그 컴포넌트

#### useDialog 훅으로 관리
```tsx
const { openDialog, closeDialog } = useDialog()

// 다이얼로그 열기
const handleOpenDialog = () => {
  openDialog('UserSearchDlg', {
    onConfirm: (selectedUser) => {
      console.log('선택된 사용자:', selectedUser)
    }
  })
}
```

**기본 제공 다이얼로그**:
- `UserSearchDlg`: 사용자 검색
- `DepartmentSearchDlg`: 부서 검색
- `CodeDetailDlg`: 코드 상세
- `MenuDetailDlg`: 메뉴 상세
- `CustomDlg`: 커스텀 다이얼로그

---

## 커스텀 훅 사용법

### 1. usePageManagement
페이지 타이틀 및 히스토리 관리
```tsx
const { pageTitle } = usePageManagement('사용자 관리')
```

### 2. useSearchForm
검색 폼 상태 관리
```tsx
const {
  searchParam,      // API 전달용 검색 파라미터
  values,          // 폼 입력 값
  handleChange,    // input onChange 핸들러
  setValues,       // 값 직접 설정
  submitForm       // 폼 제출 (검색)
} = useSearchForm(
  initialValues,   // 초기값
  onSubmit         // 제출 시 콜백 (선택)
)
```

### 3. useApi
Axios 기반 API 호출
```tsx
const { callApi, data } = useApi({
  api: systemService.getUser,
  onSuccess: (data) => console.log(data),
  onError: (err) => console.error(err),
})

// API 호출
callApi({ userId: '12345' })
```

### 4. useSWRApi
SWR 기반 API 호출 (캐싱 + 자동 갱신)
```tsx
const { data, isLoading, error, mutate } = useSWRApi({
  api: systemService.getUserList,
  params: searchParam,
  swrOptions: {
    revalidateOnFocus: false,
  }
})
```

### 5. useDialog
다이얼로그 관리
```tsx
const { openDialog, closeDialog } = useDialog()

openDialog('UserSearchDlg', {
  onConfirm: (selectedUser) => {
    console.log(selectedUser)
    closeDialog()
  }
})
```

### 6. useAuthorization
인증 및 권한 관리
```tsx
const {
  accountMe,        // 사용자 정보 조회
  hasUserMngAuth,   // 사용자 관리 권한 확인
  hasSysMngAuth,    // 시스템 관리 권한 확인
} = useAuthorization()
```

---

## 상태 관리

### Zustand 스토어

#### useThemeStore
테마 설정 관리 (localStorage 영구 저장)
```tsx
const { themeTypeCode, setThemeTypeCode } = useThemeStore()
```

#### useAuthUserStore
인증된 사용자 정보 및 권한
```tsx
const { user, setUser, clearUser } = useAuthUserStore()
```

#### usePageHistoryStore
페이지 이력 관리 (최근 방문 3개)
```tsx
const { pageHistory, pageHistoryUpdate, pageHistoryDelete } = usePageHistoryStore()

// 페이지 추가
pageHistoryUpdate({ pageTitle: '사용자 관리', pathname: '/system/User' })
```

#### useGlobalStore
전역 애플리케이션 상태
```tsx
const { globalState, setGlobalState } = useGlobalStore()
```

---

## API 통신

### 1. API 서비스 정의
```tsx
// core/services/system.service.ts
const systemService = {
  getUserList: (params: UserSearchParam) =>
    api.get('/api/users', params),

  getUserById: (userId: string) =>
    api.get(`/api/users/${userId}`),

  createUser: (userData: UserCreateDto) =>
    api.post('/api/users', userData),
}
```

### 2. useApi 사용
```tsx
const { callApi, data } = useApi({
  api: systemService.createUser,
  onSuccess: (data) => {
    console.log('사용자 생성 성공:', data)
  },
  onError: (err) => {
    console.error('사용자 생성 실패:', err)
  }
})

// 호출
callApi(userFormData)
```

### 3. useSWRApi 사용 (목록 조회)
```tsx
const { data, isLoading, mutate } = useSWRApi({
  api: systemService.getUserList,
  params: searchParam,
})

// 데이터 재조회
mutate()
```

### 4. 인증 및 권한 처리
- **401 Unauthorized**: 자동으로 로그인 페이지로 리디렉션
- **403 Forbidden**: 권한 오류 처리
- 모든 API 요청에 `withCredentials: true` 설정 (쿠키 자동 전송)

### 5. BigInt JSON 파싱
- `json-bigint` 라이브러리로 BigInt 자동 파싱
- Long 타입 ID도 안전하게 처리

---

## 라우팅

### Multi-Layout 시스템

#### 1. Default Layout (관리 페이지)
- 인증 필요
- Header + LNB 포함
- `router-page.tsx`에 정의

```tsx
// router/router-page.tsx
const routerPage = [
  { path: '/', element: <DashboardPage />, exact: true },
  { path: '/system/User', element: <UserPage />, exact: true },
  { path: '/system/UserDetail', element: <UserDetailPage />, exact: true },
]
```

#### 2. Account Layout (로그인)
- 인증 불필요
- `router-account.tsx`에 정의

```tsx
// router/router-account.tsx
const routerAccount = [
  { path: '/login', element: <LoginPage />, exact: true },
]
```

#### 3. Landing Layout (랜딩 페이지)
- 공개 페이지
- `router-landing.tsx`에 정의

### Lazy Loading
모든 페이지는 React.lazy()를 통해 지연 로딩 권장
```tsx
const UserPage = lazy(() => import('@pages/system/User'))
```

### 네비게이션
```tsx
import { useNavigate } from 'react-router-dom'

const navigate = useNavigate()
navigate('/system/User')
navigate('/system/UserDetail', { state: { userId: '12345' } })
```

---

## 스타일링

### 1. Tailwind CSS
유틸리티 클래스 사용
```tsx
<div className='flex items-center gap-4 p-4 bg-white rounded-lg'>
  {/* 콘텐츠 */}
</div>
```

### 2. CSS 변수 기반 테마
```css
:root {
  --color-primary: #3b82f6;
  --color-secondary: #6b7280;
  --color-success: #10b981;
  --color-danger: #ef4444;
}
```

### 3. PrimeReact 테마 커스터마이징
`primereact.custom.theme.ts`에서 전역 테마 설정

### 4. Tailwind 유틸리티 함수
```tsx
import { TwPgContentInner, TwDivLine } from '@utils/tw-list-guide'

<TwPgContentInner>
  {/* 페이지 내부 콘텐츠 */}
</TwPgContentInner>
<TwDivLine />
```

---

## 개발 규칙

### 1. 파일 및 폴더 명명 규칙
- **컴포넌트**: PascalCase (예: `UserList.tsx`)
- **훅**: camelCase, use 접두사 (예: `useUserManagement.ts`)
- **서비스**: camelCase, .service 접미사 (예: `system.service.ts`)
- **타입/인터페이스**: PascalCase (예: `UserDto.ts`)

### 2. 컴포넌트 작성 규칙
- 함수형 컴포넌트 사용
- TypeScript 타입 명시
- Props는 인터페이스로 정의
```tsx
interface UserListProps {
  userId: string
  onSelect?: (user: User) => void
}

function UserList({ userId, onSelect }: UserListProps) {
  // ...
}
```

### 3. 상태 관리 규칙
- **로컬 상태**: useState
- **복잡한 로컬 상태**: useReducer
- **전역 상태**: Zustand 스토어
- **서버 상태**: SWR

### 4. API 호출 규칙
- 목록 조회: `useSWRApi` 사용 (캐싱 + 자동 갱신)
- CRUD 작업: `useApi` 사용
- 에러 핸들링은 `onError` 콜백에서 처리

### 5. 성능 최적화
- `useMemo`로 계산 비용 높은 값 메모이제이션
- `useCallback`으로 함수 메모이제이션
- React.lazy()로 컴포넌트 지연 로딩

### 6. 코드 스타일
- ESLint Airbnb 설정 준수
- Prettier 자동 포매팅
- 불필요한 console.log 제거

### 7. Git 커밋 규칙
```
feature: 새로운 기능 추가
fix: 버그 수정
refac: 코드 리팩토링
style: 코드 포매팅
docs: 문서 수정
pub: 퍼블 반영
```

---

## 예제: 새로운 페이지 추가하기

### 1단계: 페이지 컴포넌트 생성
```tsx
// pages/system/Role.tsx
import { ApiDataTableSWR, PageTitle, PageContent } from '@components/index'
import { useRoleManagement } from '@hooks/system/role/useRoleManagement'

function Page() {
  const {
    pageTitle,
    searchParam,
    dtColumns,
    topBtns,
  } = useRoleManagement()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <ApiDataTableSWR
          api={systemService.getRoleList}
          columns={dtColumns}
          dataKey='roleId'
          params={searchParam}
          topBtns={topBtns}
          isPaginator
          scrollable
        />
      </PageContent>
    </>
  )
}

export default Page
```

### 2단계: 비즈니스 로직 훅 생성
```tsx
// hooks/system/role/useRoleManagement.ts
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useMemo } from 'react'

export const useRoleManagement = () => {
  const { pageTitle } = usePageManagement('권한 관리')

  const searchParam = useMemo(() => ({}), [])

  const dtColumns = useMemo(() => [
    { header: 'NO', style: { width: '40px' }, body: cstmClmnRowIndex },
    { header: '권한 코드', field: 'roleCode', style: { width: '150px' } },
    { header: '권한명', field: 'roleName', style: { width: '200px' } },
  ], [])

  const topBtns = useMemo(() => [
    { key: 'add', action: handleAdd },
  ], [])

  return {
    pageTitle,
    searchParam,
    dtColumns,
    topBtns,
  }
}
```

### 3단계: 라우터 추가
```tsx
// router/router-page.tsx
import RolePage from '@pages/system/Role'

const routerPage = [
  // ...
  { path: '/system/Role', element: <RolePage />, exact: true },
]
```

### 4단계: API 서비스 추가
```tsx
// core/services/system.service.ts
const systemService = {
  // ...
  getRoleList: (params: RoleSearchParam) =>
    api.get('/api/roles', params),
}
```

---

## 트러블슈팅

### 1. TypeScript 컴파일 오류
```bash
npx tsc --noEmit
```

### 2. ESLint 오류 자동 수정
```bash
npm run lint -- --fix
```

### 3. SWR 캐시 초기화
```tsx
import { mutate } from 'swr'

mutate(() => true)  // 모든 캐시 초기화
```

### 4. 401 인증 오류
- 로그인 페이지로 자동 리디렉션
- `useAuthorization.accountMe()` 재호출

### 5. 테마 적용 안 됨
```tsx
const { initThemeTypeCode } = useThemeStore()
useEffect(() => {
  initThemeTypeCode()
}, [])
```

---

## 추가 리소스

- [PrimeReact 공식 문서](https://primereact.org/)
- [Tailwind CSS 문서](https://tailwindcss.com/docs)
- [SWR 문서](https://swr.vercel.app/)
- [Zustand 문서](https://zustand-demo.pmnd.rs/)
- [Formik 문서](https://formik.org/docs/overview)

---

**문서 버전**: 1.1
**최종 수정일**: 2025-12-05