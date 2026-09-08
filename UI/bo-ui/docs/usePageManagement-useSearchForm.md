# usePageManagement & useSearchForm 가이드

## 개요

`usePageManagement`와 `useSearchForm`은 Bo-ui 프로젝트에서 페이지와 검색 기능을 표준화하기 위한 공통 훅입니다. 두 훅은 대부분의 관리 페이지(useDepartmentManagement, useUserManagement 등)에서 함께 사용되어 일관된 페이지 관리 및 검색 기능을 제공합니다.

---

## 1. usePageManagement

### 목적
- 페이지 제목과 경로를 관리
- 페이지 히스토리를 localStorage에 자동 저장
- 브레드크럼(breadcrumb) 및 최근 방문 페이지 표시에 활용

### 구현 방식

```typescript
// /Users/gimjuncheol/Documents/idrsystem/GCgenome/bo-ui/src/hooks/shared/usePageManagement.ts
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

export const usePageManagement = (pageTitle: string) => {
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    console.log('usePageManagement', pageTitle, pathname)
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageTitle])

  return {
    pageTitle,
    pathname,
  }
}
```

### 동작 원리

#### 1. 페이지 히스토리 자동 업데이트
- 컴포넌트가 마운트되거나 `pathname`/`pageTitle`이 변경될 때 자동 실행
- Zustand의 `usePageHistoryStore`를 통해 전역 상태 관리
- localStorage에 영구 저장 (브라우저 닫아도 유지)

#### 2. 페이지 히스토리 저장 규칙
```typescript
// usePageHistoryStore.ts 핵심 로직
pageHistoryUpdate: ({ pageTitle, pathname }) => {
  const currentHistory = get().pageHistory
  const exists = currentHistory.some(page => page.pathname === pathname)

  if (!exists) {
    const newHistory = [...currentHistory]
    if (newHistory.length >= 3) {
      newHistory.pop() // 3개 초과 시 가장 오래된 항목 제거
    }
    newHistory.unshift({ pageTitle, pathname }) // 맨 앞에 추가
    set({ pageHistory: newHistory })
  }
}
```

**규칙**:
- 최대 3개의 페이지 히스토리 유지
- 중복된 pathname은 저장하지 않음
- 새로운 페이지는 항상 맨 앞에 추가 (최신순)
- localStorage 키: `page-history-storage`

### 사용 예시

#### 기본 사용법
```typescript
export const useUserManagement = () => {
  const { pageTitle } = usePageManagement('사용자 관리')

  return {
    pageTitle, // "사용자 관리"
  }
}
```

#### 실제 컴포넌트에서 활용
```typescript
function UserManagementPage() {
  const { pageTitle } = useUserManagement()

  return (
    <div>
      <PageTitle title={pageTitle} /> {/* "사용자 관리" */}
      {/* 페이지 컨텐츠 */}
    </div>
  )
}
```

### 페이지 히스토리 조회

```typescript
import { usePageHistoryStore } from '@store/usePageHistoryStore'

function RecentPagesWidget() {
  const { pageHistory } = usePageHistoryStore()

  return (
    <ul>
      {pageHistory.map(page => (
        <li key={page.pathname}>
          <a href={page.pathname}>{page.pageTitle}</a>
        </li>
      ))}
    </ul>
  )
}
```

### 장점
- ✅ **자동화**: 페이지 진입 시 자동으로 히스토리 업데이트
- ✅ **일관성**: 모든 페이지에서 동일한 방식으로 제목 관리
- ✅ **영속성**: localStorage를 통한 영구 저장
- ✅ **간단함**: 한 줄로 페이지 관리 완료

---

## 2. useSearchForm

### 목적
- 검색 폼 상태 관리 표준화
- Formik 통합으로 폼 검증 및 핸들링 간소화
- 검색 파라미터와 UI 상태의 분리 관리

### 구현 방식

```typescript
// /Users/gimjuncheol/Documents/idrsystem/GCgenome/bo-ui/src/hooks/shared/useSearchForm.ts
import { useFormik, FormikConfig } from 'formik'
import { useState } from 'react'

export const useSearchForm = <T extends Record<string, any>>(
  initialValues: T,
  onSubmit: (values: T) => void,
  formikConfig?: Partial<FormikConfig<T>>
) => {
  const [searchParam, setSearchParam] = useState<T>(initialValues)

  const formik = useFormik<T>({
    initialValues,
    onSubmit: (values) => {
      onSubmit(values)
      setSearchParam(values)
    },
    ...formikConfig
  })

  const handleReset = () => {
    formik.setValues(initialValues)
    setSearchParam(initialValues)
  }

  const setSearchParams = (params: T) => {
    formik.setValues(params)
    setSearchParam(params)
  }

  return {
    searchParam,      // 실제 검색에 사용될 파라미터
    formik,           // Formik 전체 객체
    values: formik.values,           // 현재 폼 값
    handleChange: formik.handleChange,
    setValues: formik.setValues,
    submitForm: formik.submitForm,
    handleReset,
    setSearchParams,
  }
}
```

### 동작 원리

#### 1. 이중 상태 관리
```typescript
const [searchParam, setSearchParam] = useState<T>(initialValues) // API 호출용
const formik = useFormik<T>({ ... })  // 폼 입력 관리용
```

**왜 두 개의 상태를 관리할까?**
- `formik.values`: 사용자가 **입력 중인** 값 (실시간 변경)
- `searchParam`: **실제 검색에 사용될** 확정된 값 (제출 시에만 변경)

**예시 시나리오**:
```typescript
// 1. 사용자가 검색어 입력 중
formik.values.keyword = "홍길"  // 입력 중...
searchParam.keyword = ""         // 아직 검색 안 함

// 2. 검색 버튼 클릭 (submitForm 호출)
formik.values.keyword = "홍길동"  // 완성된 검색어
searchParam.keyword = "홍길동"    // 이제 API 호출!
```

#### 2. Formik 통합
- `useFormik`을 내부적으로 사용하여 폼 검증, 에러 처리 등을 지원
- 필요 시 `formikConfig`로 validationSchema, validateOnChange 등 설정 가능

#### 3. 제출 플로우
```typescript
// submitForm 호출 시:
formik.onSubmit(values)
  → onSubmit(values)        // 사용자 정의 콜백 실행
  → setSearchParam(values)  // 검색 파라미터 업데이트
```

### 사용 예시

#### 예시 1: 사용자 관리 (useUserManagement)

```typescript
// 1. 검색 파라미터 타입 정의
const initialSearchValues: UserSearchParam = {
  keyword: '',
  searchType: SearchType.ALL,
  useYn: 'Y',
}

// 2. useSearchForm 훅 사용
const { searchParam, values, handleChange, setValues, submitForm } =
  useSearchForm(initialSearchValues, searchValues => {
    console.log('검색 조건:', searchValues)

    // enum을 문자열로 변환해서 서버로 전달
    const searchParamForServer = {
      ...searchValues,
      searchType: SearchType[searchValues.searchType],
    }
    console.log('서버로 전달할 searchParam:', searchParamForServer)
  })

// 3. 컴포넌트에서 사용
return {
  searchParam,  // ApiDataTable에 전달할 검색 파라미터
  values,       // 폼 입력 필드에 바인딩
  handleChange, // 입력 변경 핸들러
  submitForm,   // 검색 버튼 클릭 핸들러
}
```

**실제 컴포넌트 사용**:
```typescript
function UserManagementPage() {
  const {
    searchParam,
    values,
    handleChange,
    submitForm,
    dtColumns,
    topBtns
  } = useUserManagement()

  return (
    <div>
      {/* 검색 폼 */}
      <FormInput
        name="keyword"
        value={values.keyword}
        onChange={handleChange}
      />
      <Button onClick={submitForm}>검색</Button>

      {/* 검색 결과 테이블 */}
      <ApiDataTableSWR
        api={systemService.getUserList}
        params={searchParam}  // 검색 파라미터 전달
        columns={dtColumns}
        topBtns={topBtns}
      />
    </div>
  )
}
```

#### 예시 2: 부서 관리 (useDepartmentManagement)

```typescript
// 간단한 검색 폼
const initialSearchValues: SearchFormValues = {
  firstName: '',
  lastName: '',
  email: '',
}

const { values, handleChange, submitForm, setValues } = useSearchForm(
  initialSearchValues,
  submitValues => {
    alert(JSON.stringify(submitValues, null, 2))
  }
)

// 검색 초기화
const handleInitializeSearch = useCallback(() => {
  setValues(initialSearchValues)
}, [setValues])
```

#### 예시 3: Validation Schema 추가

```typescript
import * as Yup from 'yup'

const validationSchema = Yup.object({
  keyword: Yup.string().min(2, '최소 2글자 이상 입력하세요'),
  email: Yup.string().email('올바른 이메일 형식이 아닙니다'),
})

const { values, handleChange, submitForm } = useSearchForm(
  initialSearchValues,
  searchValues => {
    // 검색 로직
  },
  {
    validationSchema,        // Yup 스키마 추가
    validateOnChange: true,  // 입력 시마다 검증
  }
)
```

### 제공하는 API

| 속성 | 타입 | 설명 |
|------|------|------|
| `searchParam` | `T` | API 호출에 사용할 확정된 검색 파라미터 |
| `formik` | `FormikProps<T>` | Formik 전체 객체 (고급 기능 사용 시) |
| `values` | `T` | 현재 폼 입력 값 |
| `handleChange` | `(e: ChangeEvent) => void` | 입력 필드 변경 핸들러 |
| `setValues` | `(values: T) => void` | 폼 값 일괄 설정 |
| `submitForm` | `() => void` | 검색 실행 (onSubmit 호출) |
| `handleReset` | `() => void` | 폼 초기화 |
| `setSearchParams` | `(params: T) => void` | 검색 파라미터 직접 설정 |

### 고급 사용 패턴

#### 패턴 1: Enum 처리
```typescript
const { searchParam, values, handleChange } = useSearchForm(
  initialSearchValues,
  searchValues => {
    // Enum → 문자열 변환
    const serverParams = {
      ...searchValues,
      searchType: SearchType[searchValues.searchType], // "ALL" 등
    }
    callApi(serverParams)
  }
)

// 커스텀 핸들러
const handleSearchTypeChange = useCallback(
  (e: any) => {
    const selectedEnum = e.value.name as SearchType
    handleChange({
      target: { name: 'searchType', value: selectedEnum },
    })
  },
  [handleChange]
)
```

#### 패턴 2: 외부 상태와 동기화
```typescript
const { setValues, submitForm } = useSearchForm(
  initialSearchValues,
  onSubmit
)

// URL 파라미터에서 검색 조건 복원
useEffect(() => {
  const urlParams = new URLSearchParams(location.search)
  setValues({
    keyword: urlParams.get('keyword') || '',
    searchType: urlParams.get('type') || SearchType.ALL,
  })
  submitForm() // 자동 검색 실행
}, [location.search])
```

#### 패턴 3: 조건부 검색 실행
```typescript
const { submitForm } = useSearchForm(
  initialSearchValues,
  searchValues => {
    // 최소 조건 체크
    if (!searchValues.keyword && !searchValues.searchType) {
      alert('검색 조건을 입력하세요')
      return
    }

    // 검색 실행
    callSearchApi(searchValues)
  }
)
```

### 장점
- ✅ **타입 안정성**: 제네릭으로 검색 파라미터 타입 보장
- ✅ **상태 분리**: UI 입력 상태와 검색 파라미터 분리로 명확한 데이터 흐름
- ✅ **Formik 통합**: 검증, 에러 처리 등 폼 기능 즉시 사용 가능
- ✅ **재사용성**: 모든 검색 폼에서 동일한 패턴 적용
- ✅ **확장성**: validationSchema, custom handlers 등 쉽게 확장

---

## 3. 두 훅을 함께 사용하는 패턴

### 전형적인 관리 페이지 구조

```typescript
export const useUserManagement = () => {
  // 1. 페이지 관리
  const { pageTitle } = usePageManagement('사용자 관리')

  // 2. 검색 폼 관리
  const { searchParam, values, handleChange, setValues, submitForm } =
    useSearchForm(initialSearchValues, searchValues => {
      console.log('검색 조건:', searchValues)
    })

  // 3. 기타 비즈니스 로직
  const navigate = useNavigate()

  const handleNavigateToDetail = useCallback(() => {
    navigate('/system/UserDetail')
  }, [])

  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
  }, [setValues])

  // 4. UI 구성 요소
  const dtColumns = useMemo(() => [ /* ... */ ], [])
  const topBtns = useMemo(() => [ /* ... */ ], [])

  // 5. 반환
  return {
    // 페이지 정보
    pageTitle,

    // 검색 관련
    searchParam,
    values,
    handleChange,
    submitForm,
    handleInitializeSearch,

    // UI 구성
    dtColumns,
    topBtns,

    // 액션
    handleNavigateToDetail,
  }
}
```

### 컴포넌트에서 사용

```typescript
function UserManagementPage() {
  const {
    pageTitle,
    searchParam,
    values,
    handleChange,
    submitForm,
    handleInitializeSearch,
    dtColumns,
    topBtns,
  } = useUserManagement()

  return (
    <PageContent>
      <PageTitle title={pageTitle} />

      <SearchForm>
        <FormInput
          name="keyword"
          value={values.keyword}
          onChange={handleChange}
        />
        <SearchFormBtns
          onSearch={submitForm}
          onInitialize={handleInitializeSearch}
        />
      </SearchForm>

      <ApiDataTableSWR
        api={systemService.getUserList}
        params={searchParam}
        columns={dtColumns}
        topBtns={topBtns}
        isPaginator
        title="사용자 목록"
      />
    </PageContent>
  )
}
```

---

## 4. 실제 프로젝트 예시 비교

### useUserManagement.ts (사용자 관리)

```typescript
export const useUserManagement = () => {
  // 페이지 관리
  const { pageTitle } = usePageManagement('사용자 관리')

  // 검색 폼
  const { searchParam, values, handleChange, setValues, submitForm } =
    useSearchForm(initialSearchValues, searchValues => {
      const searchParamForServer = {
        ...searchValues,
        searchType: SearchType[searchValues.searchType],
      }
      console.log('서버로 전달할 searchParam:', searchParamForServer)
    })

  // 검색 타입 옵션
  const searchTypeOptions = useMemo(
    () => [
      { name: SearchType.ALL, code: '전체' },
      { name: SearchType.USER_NAME, code: '사용자명' },
      { name: SearchType.EMAIL, code: '이메일' },
      { name: SearchType.DEPT_CODE, code: '부서코드' },
    ],
    []
  )

  // 검색 타입 변경 핸들러
  const handleSearchTypeChange = useCallback(
    (e: any) => {
      const selectedEnum = e.value.name as SearchType
      handleChange({
        target: { name: 'searchType', value: selectedEnum },
      })
    },
    [handleChange]
  )

  return {
    pageTitle,
    searchParam,
    values,
    handleChange,
    handleSearchTypeChange,
    submitForm,
    searchTypeOptions,
  }
}
```

### useDepartmentManagement.ts (부서 관리)

```typescript
export const useDepartmentManagement = () => {
  // 페이지 관리
  const { pageTitle } = usePageManagement('부서관리')

  // 검색 폼
  const { values, handleChange, submitForm, setValues } = useSearchForm(
    initialSearchValues,
    submitValues => {
      alert(JSON.stringify(submitValues, null, 2))
    }
  )

  // 부서 관련 상태
  const [selectedDepartment, setSelectedDepartment] =
    useState<DepartmentTreeNode | null>(null)

  // 검색 초기화
  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
  }, [setValues])

  return {
    pageTitle,
    values,
    handleChange,
    submitForm,
    handleInitializeSearch,
    selectedDepartment,
  }
}
```

---

## 5. 주요 차이점 및 선택 가이드

### usePageManagement

| 특징 | 설명 |
|------|------|
| **필수 여부** | 모든 페이지에서 사용 권장 |
| **파라미터** | 페이지 제목 하나만 전달 |
| **반환값** | `pageTitle`, `pathname` |
| **부수효과** | 페이지 히스토리 자동 저장 |
| **사용 위치** | 커스텀 훅 최상단 |

### useSearchForm

| 특징 | 설명 |
|------|------|
| **필수 여부** | 검색 기능이 있는 페이지에서 사용 |
| **파라미터** | `initialValues`, `onSubmit`, `formikConfig` (선택) |
| **반환값** | `searchParam`, Formik 관련 API 다수 |
| **부수효과** | 없음 (순수 상태 관리) |
| **사용 위치** | 검색 폼이 필요한 페이지 |

---

## 6. 트러블슈팅

### 문제 1: searchParam이 업데이트되지 않음

**원인**: `submitForm`을 호출하지 않고 `handleChange`만 사용
```typescript
// ❌ 잘못된 사용
<Button onClick={() => console.log(searchParam)}>검색</Button>
// searchParam은 아직 이전 값

// ✅ 올바른 사용
<Button onClick={submitForm}>검색</Button>
```

### 문제 2: 페이지 히스토리가 중복 저장됨

**원인**: `usePageManagement`를 여러 곳에서 호출
```typescript
// ❌ 잘못된 사용
const Component1 = () => {
  usePageManagement('페이지A')
  // ...
}
const Component2 = () => {
  usePageManagement('페이지A') // 중복!
  // ...
}

// ✅ 올바른 사용
// 커스텀 훅에서 한 번만 호출
const useMyPage = () => {
  const { pageTitle } = usePageManagement('페이지A')
  return { pageTitle }
}
```

### 문제 3: 검색 초기화가 제대로 안 됨

**원인**: `handleReset` 대신 `setValues({})`만 사용
```typescript
// ❌ 잘못된 사용
const resetSearch = () => {
  setValues({}) // searchParam은 업데이트 안 됨
}

// ✅ 올바른 사용
const { handleReset } = useSearchForm(...)
// 또는
const resetSearch = () => {
  setValues(initialSearchValues)
  submitForm() // 검색도 다시 실행
}
```

### 문제 4: Formik validation이 작동하지 않음

**원인**: `formikConfig`를 전달하지 않음
```typescript
// ❌ validation 없음
useSearchForm(initialValues, onSubmit)

// ✅ validation 추가
useSearchForm(initialValues, onSubmit, {
  validationSchema: Yup.object({
    keyword: Yup.string().required('필수 항목입니다'),
  }),
  validateOnChange: true,
})
```

---

## 7. 베스트 프랙티스

### ✅ DO

1. **모든 페이지에서 usePageManagement 사용**
   ```typescript
   const { pageTitle } = usePageManagement('페이지명')
   ```

2. **검색 파라미터 타입 명확히 정의**
   ```typescript
   interface SearchParams {
     keyword: string
     startDate: string
     endDate: string
   }
   const initialValues: SearchParams = { ... }
   ```

3. **검색 초기화는 setValues + initialValues**
   ```typescript
   const handleInitialize = () => setValues(initialSearchValues)
   ```

4. **searchParam을 API 파라미터로 직접 전달**
   ```typescript
   <ApiDataTableSWR params={searchParam} />
   ```

### ❌ DON'T

1. **페이지 제목을 하드코딩하지 말 것**
   ```typescript
   // ❌
   <PageTitle title="사용자 관리" />

   // ✅
   const { pageTitle } = usePageManagement('사용자 관리')
   <PageTitle title={pageTitle} />
   ```

2. **values를 직접 API에 전달하지 말 것**
   ```typescript
   // ❌ 입력 중인 값이 전달됨
   <ApiDataTableSWR params={values} />

   // ✅ 확정된 검색 파라미터 전달
   <ApiDataTableSWR params={searchParam} />
   ```

3. **useSearchForm 없이 검색 폼 구현하지 말 것**
   ```typescript
   // ❌ 직접 상태 관리
   const [keyword, setKeyword] = useState('')

   // ✅ useSearchForm 사용
   const { values, handleChange } = useSearchForm(...)
   ```

---

## 8. 결론

### usePageManagement
- **역할**: 페이지 제목 및 히스토리 관리
- **사용처**: 모든 페이지
- **특징**: 자동화된 페이지 이력 관리

### useSearchForm
- **역할**: 검색 폼 상태 및 제출 관리
- **사용처**: 검색 기능이 있는 페이지
- **특징**: Formik 통합, 이중 상태 관리

### 함께 사용하는 이유
1. **표준화**: 모든 관리 페이지에서 동일한 패턴
2. **생산성**: 반복 코드 제거, 빠른 페이지 개발
3. **유지보수성**: 일관된 구조로 코드 이해 및 수정 용이
4. **확장성**: 필요 시 훅 내부 로직만 수정하면 전체 적용

---

## 참고 파일

- `/src/hooks/shared/usePageManagement.ts`
- `/src/hooks/shared/useSearchForm.ts`
- `/src/hooks/system/user/useUserManagement.ts`
- `/src/hooks/system/department/useDepartmentManagement.ts`
- `/src/store/usePageHistoryStore.ts`