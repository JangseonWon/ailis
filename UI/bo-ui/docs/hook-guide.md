# Bo-ui 커스텀 훅 가이드

## 목차
1. [API 훅](#api-훅)
2. [페이지 관리 훅](#페이지-관리-훅)
3. [폼 관리 훅](#폼-관리-훅)
4. [다이얼로그 훅](#다이얼로그-훅)
5. [인증 및 권한 훅](#인증-및-권한-훅)
6. [UI 상태 훅](#ui-상태-훅)
7. [코드 관리 훅](#코드-관리-훅)
8. [파일 관리 훅](#파일-관리-훅)
9. [패턴별 훅](#패턴별-훅)
10. [유틸리티 훅](#유틸리티-훅)
11. [커스텀 훅 개발 가이드](#커스텀-훅-개발-가이드)
12. [훅 사용 Best Practices](#훅-사용-best-practices)

---

## API 훅

### useApi
Axios 기반 API 호출 훅입니다. CRUD 작업에 사용합니다.

**위치**: `hooks/shared/api/useApi.ts`

**특징**:
- 401 에러 시 자동 로그인 페이지 리디렉션
- 403 에러 시 권한 오류 처리
- BigInt JSON 파싱 지원
- 성공/에러/완료 콜백 지원

**Props**:
```typescript
interface UseApiProps<T, D> {
  api: (params: T, headerParams?: HeaderParams) => Promise<AxiosResponse<D>>
  onSuccess?: (data: D, params?: T) => void
  onError?: (err: AxiosError<ErrorMessage>) => void
  onComplete?: () => void
}
```

**반환값**:
```typescript
{
  callApi: (params: T) => Promise<D>
  data: D | undefined
}
```

**사용 예제**:

#### 1. 기본 사용
```tsx
const { callApi, data } = useApi({
  api: systemService.createUser,
  onSuccess: (data) => {
    console.log('사용자 생성 성공:', data)
    navigate('/system/User')
  },
  onError: (err) => {
    console.error('사용자 생성 실패:', err)
  }
})

// API 호출
const handleSubmit = () => {
  callApi(formData)
}
```

#### 2. 데이터 조회
```tsx
const { callApi: getUserDetail, data: userDetail } = useApi({
  api: systemService.getUserById,
  onSuccess: (data) => {
    setValues(data)
  }
})

useEffect(() => {
  getUserDetail({ userId: '12345' })
}, [])
```

#### 3. 수정/삭제
```tsx
const { callApi: updateUser } = useApi({
  api: systemService.updateUser,
  onSuccess: () => {
    alert('수정되었습니다.')
    navigate(-1)
  }
})

const { callApi: deleteUser } = useApi({
  api: systemService.deleteUser,
  onSuccess: () => {
    alert('삭제되었습니다.')
    navigate('/system/User')
  }
})
```

---

### useSWRApi
SWR 기반 API 호출 훅입니다. 캐싱과 자동 갱신이 필요한 목록 조회에 사용합니다.

**위치**: `hooks/shared/api/useSWRApi.ts`

**특징**:
- 자동 캐싱 및 재검증
- 백그라운드 갱신
- 포커스 시 자동 갱신
- 중복 요청 제거
- 낙관적 업데이트 지원

**Props**:
```typescript
interface UseSWRApiProps<T, D> {
  api: (params: T) => Promise<AxiosResponse<D>>
  params?: T
  swrOptions?: SWRConfiguration
}
```

**반환값**:
```typescript
{
  data: D | undefined
  error: any
  isLoading: boolean
  mutate: () => void
}
```

**사용 예제**:

#### 1. 기본 목록 조회
```tsx
const { data, isLoading, error, mutate } = useSWRApi({
  api: systemService.getUserList,
  params: searchParam,
})

// 데이터 재조회
const handleRefresh = () => {
  mutate()
}
```

#### 2. SWR 옵션 커스터마이징
```tsx
const { data, isLoading } = useSWRApi({
  api: systemService.getUserList,
  params: searchParam,
  swrOptions: {
    revalidateOnFocus: false,    // 포커스 시 재검증 비활성화
    refreshInterval: 30000,      // 30초마다 자동 갱신
    dedupingInterval: 2000,      // 2초 내 중복 요청 제거
  }
})
```

#### 3. 조건부 데이터 페칭
```tsx
const { data } = useSWRApi({
  api: systemService.getUserById,
  params: userId ? { userId } : null,  // userId가 있을 때만 조회
})
```

---

## 페이지 관리 훅

### usePageManagement
페이지 타이틀 및 히스토리 관리 훅입니다.

**위치**: `hooks/shared/usePageManagement.ts`

**기능**:
- 페이지 타이틀 설정
- 페이지 히스토리 자동 업데이트 (최근 방문 3개)
- localStorage에 영구 저장

**사용 예제**:
```tsx
export const useUserManagement = () => {
  const { pageTitle } = usePageManagement('사용자 관리')

  return {
    pageTitle,
    // ...
  }
}
```

**페이지 히스토리 활용**:
```tsx
import { usePageHistoryStore } from '@store/usePageHistoryStore'

const { pageHistory } = usePageHistoryStore()

// 최근 방문 페이지 표시
{pageHistory.map(page => (
  <Link to={page.pathname}>{page.pageTitle}</Link>
))}
```

---

## 폼 관리 훅

### useSearchForm
검색 폼 상태 관리 훅입니다.

**위치**: `hooks/shared/useSearchForm.ts`

**기능**:
- 폼 입력 값 관리
- 검색 파라미터 변환
- 폼 제출 처리

**Props**:
```typescript
interface UseSearchFormProps<T> {
  initialValues: T
  onSubmit?: (values: T) => void
}
```

**반환값**:
```typescript
{
  searchParam: T           // API 전달용 검색 파라미터
  values: T               // 폼 입력 값
  handleChange: (e: any) => void
  setValues: (values: T) => void
  submitForm: () => void
}
```

**사용 예제**:

#### 1. 기본 사용
```tsx
const initialSearchValues = {
  keyword: '',
  searchType: SearchType.ALL,
  useYn: 'Y',
}

const { searchParam, values, handleChange, setValues, submitForm } =
  useSearchForm(initialSearchValues, searchValues => {
    console.log('검색 조건:', searchValues)
  })

// 검색 폼
<FormInput
  name='keyword'
  value={values.keyword}
  onChange={handleChange}
/>

<SearchFormBtns
  initialize={() => setValues(initialSearchValues)}
  submitForm={submitForm}
/>

// 데이터 테이블에 전달
<ApiDataTableSWR
  params={searchParam}
/>
```

#### 2. 셀렉트 박스 연동
```tsx
const handleSearchTypeChange = (e: any) => {
  handleChange({
    target: { name: 'searchType', value: e.value.name }
  })
}

<FormSelect
  name='searchType'
  options={searchTypeOptions}
  value={searchTypeOptions.find(o => o.name === values.searchType)}
  onChange={handleSearchTypeChange}
/>
```

---

### useBackwardState
페이지 뒤로가기 시 이전 상태 복원 훅입니다.

**위치**: `hooks/shared/useBackwardState.ts`

**사용 예제**:
```tsx
const { state, setState } = useBackwardState({
  selectedId: null,
  filters: {},
})

// 상태 저장
setState({ selectedId: '12345' })

// 다른 페이지로 이동 후 뒤로가기 시 상태 복원됨
```

---

## 다이얼로그 훅

### useDialog
다이얼로그 상태 관리 훅입니다.

**위치**: `hooks/shared/useDialog.ts`

**반환값**:
```typescript
{
  openDialog: (name: string, props?: any) => void
  closeDialog: () => void
  dialogState: {
    isOpen: boolean
    dialogName: string
    dialogProps: any
  }
}
```

**사용 예제**:

#### 1. 사용자 검색 다이얼로그
```tsx
const { openDialog, closeDialog } = useDialog()

const handleOpenUserSearch = () => {
  openDialog('UserSearchDlg', {
    onConfirm: (selectedUser) => {
      setValues({
        ...values,
        userId: selectedUser.userId,
        userName: selectedUser.userName,
      })
      closeDialog()
    }
  })
}
```

#### 2. 확인 다이얼로그
```tsx
const handleDelete = () => {
  openDialog('CustomDlg', {
    title: '삭제 확인',
    content: <div>정말 삭제하시겠습니까?</div>,
    onConfirm: () => {
      callDeleteApi()
      closeDialog()
    },
    onCancel: () => {
      closeDialog()
    }
  })
}
```

#### 3. 부서 검색 다이얼로그
```tsx
const handleOpenDepartmentSearch = () => {
  openDialog('DepartmentSearchDlg', {
    onConfirm: (selectedDept) => {
      setValues({
        ...values,
        deptId: selectedDept.deptId,
        deptName: selectedDept.deptName,
      })
      closeDialog()
    }
  })
}
```

---

## 인증 및 권한 훅

### useAuthorization
사용자 인증 정보 조회 훅입니다.

**위치**: `hooks/shared/useAuthorization.ts`

**기능**:
- 사용자 정보 조회 및 스토어 저장
- 401/403 에러 시 자동 리디렉션
- 인증이 필요 없는 경로 처리

**반환값**:
```typescript
{
  accountMe: () => Promise<void>  // 사용자 정보 조회
}
```

**사용 예제**:

#### 1. 사용자 정보 조회 (App.tsx에서)
```tsx
const { accountMe } = useAuthorization()
const { pathname } = useLocation()

useEffect(() => {
  const noAuthPaths = ['/login']
  if (!noAuthPaths.includes(pathname)) {
    accountMe()  // 인증이 필요한 페이지에서 사용자 정보 조회
  }
}, [pathname])
```

#### 2. 권한별 UI 표시 (useAuthUserStore 사용)
```tsx
import { useAuthUserStore } from '@store/useAuthUserStore'

const {
  authEmployee,
  hasSalesOfficeAuth,
  hasSalesTeamAuth,
  hasSalesMngAuth,
  hasDataProcessAuth,
} = useAuthUserStore()

return (
  <>
    <div>사용자: {authEmployee?.userNm}</div>

    {hasSalesOfficeAuth() && (
      <Button>영업소 기능</Button>
    )}
    {hasSalesTeamAuth() && (
      <Button>영업팀 기능</Button>
    )}
    {hasDataProcessAuth() && (
      <Button>시스템 관리</Button>
    )}
  </>
)
```

#### 3. 권한 확인 후 작업
```tsx
import { useAuthUserStore } from '@store/useAuthUserStore'

const { hasSalesMngAuth } = useAuthUserStore()

const handleDeleteUser = () => {
  if (!hasSalesMngAuth()) {
    alert('권한이 없습니다.')
    return
  }

  deleteUser()
}
```

---

### useAuthUserStore (권한 관리)
사용자 인증 정보 및 권한을 관리하는 Zustand 스토어입니다.

**위치**: `store/useAuthUserStore.ts`

**제공 권한 체크 함수**:
```typescript
{
  authEmployee: AdminInfoDto | undefined
  hasSalesOfficeAuth: () => boolean      // 영업소 담당자
  hasSalesTeamAuth: () => boolean        // 영업팀 담당자
  hasSalesMngAuth: () => boolean         // 영업관리 담당자
  hasMarketingAuth: () => boolean        // 마케팅 담당자
  hasBusinessMngAuth: () => boolean      // 경영관리 담당자
  hasTestTeamAuth: () => boolean         // 검사팀 담당자
  hasPickupAuth: () => boolean           // 수거 담당자
  hasDataProcessAuth: () => boolean      // 전산(시스템) 담당자
  setAuthEmployee: (authEmployee?: AdminInfoDto) => void
}
```

**사용 예제**:
```tsx
const {
  authEmployee,
  hasDataProcessAuth,
  hasSalesMngAuth,
} = useAuthUserStore()

// 사용자 정보 표시
console.log('사용자명:', authEmployee?.userNm)
console.log('권한 목록:', authEmployee?.authorities)

// 권한별 기능 제어
if (hasDataProcessAuth()) {
  // 시스템 관리 기능
}

if (hasSalesMngAuth()) {
  // 영업 관리 기능
}
```

---

## UI 상태 훅

### useLnb
좌측 네비게이션(LNB) 상태 관리 훅입니다.

**위치**: `hooks/shared/useLnb.ts`

**반환값**:
```typescript
{
  isLnbOpen: boolean
  toggleLnb: () => void
  openLnb: () => void
  closeLnb: () => void
}
```

**사용 예제**:
```tsx
const { isLnbOpen, toggleLnb } = useLnb()

<button onClick={toggleLnb}>
  {isLnbOpen ? '닫기' : '열기'}
</button>

<Lnb isOpen={isLnbOpen} />
```

---

### useDrawer
드로어 상태 관리 훅입니다.

**위치**: `hooks/shared/useDrawer.ts`

**반환값**:
```typescript
{
  isOpen: boolean
  openDrawer: () => void
  closeDrawer: () => void
  toggleDrawer: () => void
}
```

**사용 예제**:
```tsx
const { isOpen, openDrawer, closeDrawer } = useDrawer()

<button onClick={openDrawer}>설정 열기</button>

<Drawer isOpen={isOpen} onClose={closeDrawer}>
  {/* 드로어 콘텐츠 */}
</Drawer>
```

---

### useDevice
디바이스 타입 감지 훅입니다.

**위치**: `hooks/shared/useDevice.ts`

**반환값**:
```typescript
{
  isMobile: boolean
  isTablet: boolean
  isDesktop: boolean
}
```

**사용 예제**:
```tsx
const { isMobile, isDesktop } = useDevice()

return (
  <>
    {isMobile && <MobileMenu />}
    {isDesktop && <DesktopMenu />}
  </>
)
```

---

## 코드 관리 훅

### useSystemCode
시스템 코드 관리 훅입니다.

**위치**: `hooks/shared/useSystemCode.ts`

**기능**:
- 시스템 코드 조회 및 캐싱
- 코드 그룹별 조회
- 자동 갱신 및 동기화

**사용 예제**:
```tsx
const { getSystemCode, systemCodes } = useSystemCode()

// 코드 조회
const statusCodes = getSystemCode('STATUS_TYPE')
```

---

### useBusinessCode
사업 코드 관리 훅입니다.

**위치**: `hooks/shared/useBusinessCode.ts`

**기능**:
- 사업 코드 조회 및 관리
- 코드 필터링
- 캐싱 지원

**사용 예제**:
```tsx
const { getBusinessCode, businessCodes } = useBusinessCode()

const categoryCodes = getBusinessCode('CATEGORY')
```

---

### useReferenceData
참조 데이터 관리 훅입니다.

**위치**: `hooks/shared/useReferenceData.ts`

**기능**:
- 공통 참조 데이터 조회
- 다중 데이터 소스 관리
- 자동 캐싱

**사용 예제**:
```tsx
const { getReferenceData, isLoading } = useReferenceData()

const departments = getReferenceData('departments')
```

---

## 파일 관리 훅

### useFileUpload
파일 업로드 관리 훅입니다.

**위치**: `hooks/shared/useFileUpload.ts`

**기능**:
- 파일 선택 및 업로드
- 진행률 추적
- 파일 검증 (크기, 타입)
- 미리보기 지원

**Props**:
```typescript
interface UseFileUploadProps {
  maxSize?: number           // 최대 파일 크기 (bytes)
  accept?: string[]         // 허용 파일 타입
  multiple?: boolean        // 다중 파일 선택
  onUploadComplete?: (files: File[]) => void
}
```

**반환값**:
```typescript
{
  files: File[]
  uploadProgress: number
  handleFileSelect: (e: React.ChangeEvent<HTMLInputElement>) => void
  removeFile: (index: number) => void
  uploadFiles: () => Promise<void>
  clearFiles: () => void
}
```

**사용 예제**:
```tsx
const {
  files,
  uploadProgress,
  handleFileSelect,
  removeFile,
  uploadFiles,
} = useFileUpload({
  maxSize: 10 * 1024 * 1024,  // 10MB
  accept: ['.pdf', '.jpg', '.png'],
  multiple: true,
  onUploadComplete: (uploadedFiles) => {
    console.log('업로드 완료:', uploadedFiles)
  }
})

return (
  <>
    <input
      type="file"
      onChange={handleFileSelect}
      accept=".pdf,.jpg,.png"
      multiple
    />

    {files.map((file, index) => (
      <div key={index}>
        {file.name}
        <button onClick={() => removeFile(index)}>삭제</button>
      </div>
    ))}

    <button onClick={uploadFiles}>업로드</button>
    {uploadProgress > 0 && <Progress value={uploadProgress} />}
  </>
)
```

---

## 패턴별 훅

### useMasterDetailView
마스터-디테일 패턴 관리 훅입니다.

**위치**: `hooks/shared/useMasterDetailView.ts`

**기능**:
- 마스터 목록/트리 선택 관리
- 디테일 데이터 자동 조회
- 선택 상태 동기화

**사용 예제**:
```tsx
const {
  selectedMaster,
  setSelectedMaster,
  detailData,
  isDetailLoading,
} = useMasterDetailView({
  masterDataSource: departmentList,
  detailApi: systemService.getUsersByDepartment,
})

// 마스터 선택 시
const handleMasterClick = (dept) => {
  setSelectedMaster(dept)
  // 자동으로 디테일 데이터 조회됨
}
```

---

### usePathParamPagination
URL 파라미터 기반 페이지네이션 훅입니다.

**위치**: `hooks/shared/usePathParamPagination.ts`

**기능**:
- URL 쿼리 스트링으로 페이지 상태 관리
- 브라우저 뒤로가기 지원
- 페이지 공유 가능

**사용 예제**:
```tsx
const { page, pageSize, setPage, setPageSize } = usePathParamPagination()

<DataTable
  page={page}
  pageSize={pageSize}
  onPageChange={setPage}
/>
```

---

### useAutoSelectTree
트리 자동 선택 훅입니다.

**위치**: `hooks/shared/useAutoSelectTree.ts`

**기능**:
- 트리 로드 시 첫 번째 노드 자동 선택
- 이전 선택 복원
- 트리 확장/축소 관리

**사용 예제**:
```tsx
const { selectedNode, handleNodeSelect } = useAutoSelectTree({
  treeData,
  autoSelectFirst: true,
})
```

---

## 유틸리티 훅

### useDisplayName
사용자 표시명 관리 훅입니다.

**위치**: `hooks/shared/useDisplayName.ts`

**기능**:
- 사용자 ID를 이름으로 변환
- 캐싱 지원
- 일괄 조회

**사용 예제**:
```tsx
const { getDisplayName } = useDisplayName()

const userName = getDisplayName(userId)
```

---

### useDaumPostcodeScript
다음 우편번호 스크립트 로딩 훅입니다.

**위치**: `hooks/shared/useDaumPostcodeScript.ts`

**기능**:
- 다음 우편번호 서비스 스크립트 동적 로딩
- 스크립트 중복 로드 방지

**사용 예제**:
```tsx
const { isLoaded, loadScript } = useDaumPostcodeScript()

useEffect(() => {
  loadScript()
}, [])
```

---

### useDialogTemplate
다이얼로그 템플릿 훅입니다.

**위치**: `hooks/shared/useDialogTemplate.tsx`

**기능**:
- 공통 다이얼로그 레이아웃 제공
- 헤더/바디/푸터 구조화
- 닫기 핸들러 자동 처리

**사용 예제**:
```tsx
const DialogContent = () => {
  const { renderDialog } = useDialogTemplate({
    title: '사용자 상세',
    onClose: handleClose,
  })

  return renderDialog(
    <div>다이얼로그 내용</div>
  )
}
```

---

## 커스텀 훅 개발 가이드

### 1. 훅 작성 규칙

#### 네이밍
- `use` 접두사 사용
- camelCase
- 명확한 목적 표현

```tsx
// Good
useUserManagement
useSearchForm
useMasterDetailView

// Bad
UserManagement
userHook
useHook
```

#### 단일 책임 원칙
하나의 훅은 하나의 책임만 가져야 합니다.

```tsx
// Good - 각각의 훅이 명확한 책임을 가짐
const { searchParam, values, handleChange } = useSearchForm(...)
const { openDialog, closeDialog } = useDialog()

// Bad - 너무 많은 책임
const {
  searchParam,
  dialogOpen,
  userData,
  apiCall
} = useEverything()
```

### 2. 훅 구조 패턴

#### 기본 구조
```tsx
export const useCustomHook = (config: Config) => {
  // 1. 상태 정의
  const [state, setState] = useState(initialState)

  // 2. 다른 훅 사용
  const { data } = useApi(...)

  // 3. 이펙트
  useEffect(() => {
    // 부수 효과
  }, [deps])

  // 4. 핸들러 함수
  const handleAction = useCallback(() => {
    // 로직
  }, [deps])

  // 5. 계산된 값
  const computedValue = useMemo(() => {
    // 계산
  }, [deps])

  // 6. 반환값
  return {
    state,
    handleAction,
    computedValue,
  }
}
```

#### 타입 정의
```tsx
interface UseCustomHookConfig {
  initialValue: string
  onSuccess?: (data: any) => void
}

interface UseCustomHookReturn {
  value: string
  setValue: (value: string) => void
  isValid: boolean
}

export const useCustomHook = (
  config: UseCustomHookConfig
): UseCustomHookReturn => {
  // ...
}
```

### 3. 훅 조합 패턴

복잡한 로직은 여러 작은 훅으로 분리하고 조합합니다.

```tsx
// 작은 훅들
const useUserData = (userId: string) => { /* ... */ }
const useUserPermissions = (userId: string) => { /* ... */ }
const useUserSettings = (userId: string) => { /* ... */ }

// 조합 훅
export const useUserProfile = (userId: string) => {
  const userData = useUserData(userId)
  const permissions = useUserPermissions(userId)
  const settings = useUserSettings(userId)

  return {
    ...userData,
    ...permissions,
    ...settings,
  }
}
```

### 4. 성능 최적화

#### useCallback 사용
```tsx
const handleClick = useCallback(() => {
  doSomething(value)
}, [value])
```

#### useMemo 사용
```tsx
const expensiveValue = useMemo(() => {
  return computeExpensiveValue(a, b)
}, [a, b])
```

#### 의존성 배열 관리
```tsx
// Good - 필요한 의존성만 포함
useEffect(() => {
  fetchData(id)
}, [id])

// Bad - 불필요한 재실행
useEffect(() => {
  fetchData(id)
}, [id, data, status, ...])
```

---

## 훅 사용 Best Practices

### 1. 조건부 훅 호출 금지
```tsx
// Bad
if (condition) {
  const { data } = useApi(...)
}

// Good
const { data } = useApi(...)
if (condition && data) {
  // use data
}
```

### 2. 훅은 최상위에서만 호출
```tsx
// Bad
function Component() {
  if (condition) {
    const [state, setState] = useState(0)
  }
}

// Good
function Component() {
  const [state, setState] = useState(0)
  if (condition) {
    // use state
  }
}
```

### 3. 커스텀 훅에서 다른 훅 사용
```tsx
export const useCustomHook = () => {
  const navigate = useNavigate()  // ✅ OK
  const { callApi } = useApi(...)  // ✅ OK

  return { ... }
}
```

---

**문서 버전**: 1.1
**최종 수정일**: 2025-12-05