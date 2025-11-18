# FormAutoInput 사용 가이드

## 목차
1. [개요](#개요)
2. [기본 사용법](#기본-사용법)
3. [Props 상세 설명](#props-상세-설명)
4. [실제 사용 예시](#실제-사용-예시)
5. [구현 원리](#구현-원리)
6. [문제 해결](#문제-해결)

---

## 개요

`FormAutoInput`은 PrimeReact의 `AutoComplete` 컴포넌트를 래핑한 공통 컴포넌트로, API 기반 자동완성 기능을 제공합니다.

### 주요 특징
- ✅ API 기반 자동완성 (디바운싱 300ms)
- ✅ 커스텀 표시 형식 지원 (`itemTemplate`)
- ✅ 선택된 원본 객체 활용 (`selectedItem`)
- ✅ 최소 검색 길이 설정
- ✅ Formik 통합 지원
- ✅ 타입 안전성

### 파일 위치
```
src/components/shared/form/FormAutoInput.tsx
```

---

## 기본 사용법

### 1. 최소 구성 (더미 데이터)

```tsx
import { FormAutoInput } from '@/components'

<FormAutoInput
  value={value}
  onChange={(e) => setValue(e.value)}
  placeholder='검색어를 입력하세요'
/>
```

**동작**:
- API 없이 더미 데이터 표시
- `"검색어-0"`, `"검색어-1"`, ... `"검색어-9"` 형식

---

### 2. API 연동 (기본)

```tsx
import { FormAutoInput } from '@/components'
import { customerService } from '@/core/services/customer/customer.service'

<FormAutoInput
  value={custName}
  onChange={(e) => setCustName(e.value)}
  apiService={customerService.getAutoCompleteCustCdNm}
  searchParamKey='custCdNm'
  displayField='custNm'
  placeholder='고객명 입력'
/>
```

**동작**:
- 사용자가 "삼성" 입력 → 300ms 대기 → API 호출
- 응답: `[{custCd: 'C001', custNm: '삼성병원'}, ...]`
- 드롭다운: "삼성병원", "삼성서울병원" 표시
- 선택 시: `custName = "삼성병원"` 저장

---

### 3. 커스텀 표시 형식 (itemTemplate + selectedItem)

```tsx
const [custName, setCustName] = useState('')
const [custCd, setCustCd] = useState('')
const [displayValue, setDisplayValue] = useState('')

<FormAutoInput
  value={displayValue}
  onChange={(e) => {
    if (e.selectedItem) {
      // 자동완성 항목 선택 시
      setDisplayValue(`${e.selectedItem.custCd} - ${e.selectedItem.custNm}`)
      setCustCd(e.selectedItem.custCd)
      setCustName(e.selectedItem.custNm)
    } else {
      // 직접 입력 시
      setDisplayValue(e.value)
      setCustName(e.value)
      setCustCd('')
    }
  }}
  apiService={customerService.getAutoCompleteCustCdNm}
  searchParamKey='custCdNm'
  displayField='custNm'
  itemTemplate={(item) => `${item.custCd} - ${item.custNm}`}
  placeholder='고객코드/명 입력'
/>
```

**동작**:
- 드롭다운: "C001 - 삼성병원", "C002 - 삼성서울병원" 표시
- 선택 시: `selectedItem`으로 원본 객체 접근하여 고객코드와 고객명 분리 저장
- 직접 입력 시: 입력한 텍스트만 저장

---

## Props 상세 설명

### 필수 Props

| Prop | 타입 | 설명 |
|------|------|------|
| `value` | `string` | 현재 입력값 |
| `onChange` | `(e: {value: string, selectedItem?: any}) => void` | 값 변경 핸들러 (`selectedItem`은 선택 시 원본 객체) |

### 선택 Props

| Prop | 타입 | 기본값 | 설명 |
|------|------|--------|------|
| `apiService` | `(params, headerParams?) => Promise<AxiosResponse<any[]>>` | - | 자동완성 API 함수 |
| `searchParamKey` | `string` | `'keyword'` | API 호출 시 검색어 파라미터 키 |
| `displayField` | `string` | - | 객체 배열에서 표시할 필드명 (예: `'custNm'`) |
| `itemTemplate` | `(item: any) => ReactNode` | - | 드롭다운 항목 커스텀 렌더링 함수 |
| `debounceTime` | `number` | `300` | 디바운싱 시간 (ms) |
| `minSearchLength` | `number` | `1` | API 호출 최소 글자 수 |
| `additionalParams` | `Record<string, any>` | `{}` | 추가 API 파라미터 |
| `placeholder` | `string` | `'검색어를 입력하세요'` | 플레이스홀더 텍스트 |
| `disabled` | `boolean` | `false` | 비활성화 여부 |
| `className` | `string` | - | 추가 CSS 클래스 |

---

## 실제 사용 예시

### 예시 1: Customer.tsx - 고객코드/명 자동완성 (권장 방식)

```tsx
// src/pages/customer/Customer.tsx
import { FormAutoInput } from '@/components'
import { customerService } from '@/core/services/customer/customer.service'

function Page() {
  const {
    custCdNmDisplay,  // "고객코드 - 고객명" 표시용
    custCdNmAutoCompleteHandleChange,  // onChange 핸들러
    customerService
  } = useCustomerManagement()

  return (
    <FormField label='고객코드/명'>
      <FormAutoInput
        name='custCdNm'
        value={custCdNmDisplay}  // 표시용 상태
        onChange={custCdNmAutoCompleteHandleChange}  // 비즈니스 로직 포함
        apiService={customerService.getAutoCompleteCustCdNm}
        searchParamKey='custCdNm'
        displayField='custNm'
        itemTemplate={(item) => `${item.custCd} - ${item.custNm}`}
        placeholder='고객코드 또는 고객명 입력'
      />
    </FormField>
  )
}
```

**Hook 내부 로직** (useCustomerManagement.ts):
```tsx
const [custCdNmDisplay, setCustCdNmDisplay] = useState('')

const custCdNmAutoCompleteHandleChange = useCallback(
  (e: { value: string; selectedItem?: any }) => {
    if (e.selectedItem) {
      // 자동완성 선택 시: 원본 객체 활용
      setCustCdNmDisplay(`${e.selectedItem.custCd} - ${e.selectedItem.custNm}`)
      handleChange({ target: { name: 'custCdNm', value: e.selectedItem.custNm } })
      handleChange({ target: { name: 'custCd', value: e.selectedItem.custCd } })
    } else {
      // 직접 입력 시
      setCustCdNmDisplay(e.value)
      handleChange({ target: { name: 'custCdNm', value: e.value } })
      handleChange({ target: { name: 'custCd', value: '' } })
    }
  },
  [handleChange]
)
```

**API 응답 예시**:
```typescript
// GET /api/sals/custs/search-custCdNm?custCdNm=삼성
[
  { custCd: 'G010009', custNm: '삼성병원' },
  { custCd: 'G010102', custNm: '삼성서울병원' }
]
```

**사용자 경험**:
1. "삼성" 입력
2. 300ms 대기
3. 드롭다운: "G010009 - 삼성병원", "G010102 - 삼성서울병원"
4. "G010009 - 삼성병원" 선택
5. `selectedItem`으로 원본 객체 접근
6. 화면에는 "G010009 - 삼성병원", 검색 파라미터에는 `custCd='G010009'`, `custNm='삼성병원'` 저장

---

### 예시 2: 추가 파라미터 전달

```tsx
<FormAutoInput
  value={userName}
  onChange={(e) => setUserName(e.value)}
  apiService={userService.getAutoCompleteUsers}
  searchParamKey='userName'
  displayField='userName'
  additionalParams={{
    deptCd: 'DT_SO',  // 영업소만 조회
    useYn: true       // 사용중인 사용자만
  }}
  itemTemplate={(item) => `${item.userId} - ${item.userName}`}
  placeholder='사용자명 입력'
/>
```

**API 호출**:
```
GET /api/users/search?userName=홍길동&deptCd=DT_SO&useYn=true
```

---

### 예시 3: Formik 통합

```tsx
import { useFormik } from 'formik'

const formik = useFormik({
  initialValues: { custCdNm: '' },
  onSubmit: (values) => {
    console.log('제출 값:', values.custCdNm)
  }
})

<FormAutoInput
  name='custCdNm'
  value={formik.values.custCdNm}
  onChange={(e) => formik.setFieldValue('custCdNm', e.value)}
  apiService={customerService.getAutoCompleteCustCdNm}
  searchParamKey='custCdNm'
  displayField='custNm'
  itemTemplate={(item) => `${item.custCd} - ${item.custNm}`}
/>
```

---

### 예시 4: 디바운싱 시간 조정

```tsx
// 빠른 응답이 필요한 경우
<FormAutoInput
  apiService={searchService.quickSearch}
  debounceTime={150}
  minSearchLength={2}
  placeholder='최소 2글자 입력'
/>

// 느린 API나 서버 부하 고려
<FormAutoInput
  apiService={searchService.heavySearch}
  debounceTime={500}
  minSearchLength={3}
  placeholder='최소 3글자 입력'
/>
```

---

## 구현 원리

### 1. 내부 동작 흐름

```
사용자 입력 "삼성"
    ↓
debounceTime(300ms) 대기
    ↓
API 호출: getAutoCompleteCustCdNm({custCdNm: "삼성"})
    ↓
응답: [{custCd: 'G010009', custNm: '삼성병원'}, ...]
    ↓
itemTemplate 적용: "G010009 - 삼성병원"
    ↓
suggestions 업데이트: ['G010009 - 삼성병원', ...]
    ↓
드롭다운 표시
    ↓
사용자 선택: "G010009 - 삼성병원"
    ↓
onChange 호출: {value: "G010009 - 삼성병원", selectedItem: {custCd: 'G010009', custNm: '삼성병원'}}
```

### 2. 핵심 코드 분석

#### (1) 디바운싱 처리

```typescript
const debounceTimerRef = useRef<NodeJS.Timeout | null>(null)

const search = useCallback((event: AutoCompleteCompleteEvent) => {
  const query = event.query.trim()

  // 이전 타이머 취소
  if (debounceTimerRef.current) {
    clearTimeout(debounceTimerRef.current)
  }

  // 새로운 타이머 설정
  debounceTimerRef.current = setTimeout(async () => {
    const response = await apiService(params)
    setSuggestions(response.data)
  }, debounceTime)
}, [apiService, debounceTime])
```

**효과**:
- "삼성병원" 입력 시 8번 API 호출 → 1번만 호출
- 서버 부하 감소, 네트워크 트래픽 최소화

---

#### (2) itemTemplate 처리

```typescript
// API 응답을 문자열 배열로 변환
const stringData = itemTemplate && displayField
  ? data.map(item => {
      const result = itemTemplate(item)
      return typeof result === 'string' ? result : String(result)
    })
  : data.map(item => (displayField ? item[displayField] : String(item)))

setSuggestions(stringData)
```

**변환 과정**:
```typescript
// 입력
[{custCd: 'G010009', custNm: '삼성병원'}, {custCd: 'G010102', custNm: '서울병원'}]

// itemTemplate 적용
['G010009 - 삼성병원', 'G010102 - 서울병원']

// suggestions 저장 (문자열 배열)
```

---

### 3. 타입 안전성

**문제**: PrimeReact AutoComplete는 `value`와 `suggestions`의 타입이 일치해야 함

**해결**:
```typescript
// ❌ 오류 발생 (타입 불일치)
value: "삼성병원" (문자열)
suggestions: [{custCd: 'G010009', custNm: '삼성병원'}] (객체 배열)

// ✅ 해결 (타입 일치)
value: "삼성병원" (문자열)
suggestions: ["G010009 - 삼성병원", "G010102 - 서울병원"] (문자열 배열)
```

---

## 문제 해결

### Q1. "Cannot convert object to primitive value" 오류

**원인**: `value`(문자열)와 `suggestions`(객체 배열)의 타입 불일치

**해결**: FormAutoInput은 내부적으로 문자열 배열로 변환하므로, `displayField`와 `itemTemplate`를 올바르게 설정하세요.

```tsx
// ✅ 올바른 사용
<FormAutoInput
  value={values.custCdNm}  // 문자열
  displayField='custNm'    // 필수!
  itemTemplate={(item) => `${item.custCd} - ${item.custNm}`}
  apiService={customerService.getAutoCompleteCustCdNm}
/>
```

---

### Q2. API가 여러 번 호출됨

**원인**: 디바운싱이 작동하지 않거나 시간이 너무 짧음

**해결**:
```tsx
<FormAutoInput
  debounceTime={500}  // 더 긴 대기 시간
  minSearchLength={2}  // 최소 2글자 이상 입력 후 호출
/>
```

---

### Q3. 드롭다운에 "코드 - 이름"이 아닌 "이름"만 표시됨

**원인**: `itemTemplate`를 사용하지 않음

**해결**:
```tsx
<FormAutoInput
  displayField='custNm'
  itemTemplate={(item) => `${item.custCd} - ${item.custNm}`}  // 추가
/>
```

---

### Q4. 다른 API 필드명 사용 시 오류

**원인**: `displayField`가 API 응답 필드와 일치하지 않음

**예시**:
```typescript
// API 응답
[{userId: 'U001', userName: '홍길동'}]

// ❌ 오류
<FormAutoInput displayField='custNm' />

// ✅ 올바름
<FormAutoInput displayField='userName' />
```

---

### Q5. 추가 파라미터 전달이 안됨

**해결**:
```tsx
<FormAutoInput
  apiService={userService.getUsers}
  additionalParams={{
    deptCd: 'DT_SO',
    useYn: true,
    status: 'ACTIVE'
  }}
/>
```

**API 호출**:
```
GET /api/users?keyword=홍길동&deptCd=DT_SO&useYn=true&status=ACTIVE
```

---

## 추가 팁

### 1. 다양한 API와 함께 사용

```tsx
// 고객 자동완성
<FormAutoInput
  apiService={customerService.getAutoCompleteCustCdNm}
  searchParamKey='custCdNm'
  displayField='custNm'
  itemTemplate={(item) => `${item.custCd} - ${item.custNm}`}
  onChange={(e) => {
    if (e.selectedItem) {
      // 선택 시: custCd, custNm 분리 저장
      handleChange({ target: { name: 'custCd', value: e.selectedItem.custCd } })
      handleChange({ target: { name: 'custNm', value: e.selectedItem.custNm } })
    } else {
      // 직접 입력 시
      handleChange({ target: { name: 'custNm', value: e.value } })
    }
  }}
/>

// 사용자 자동완성
<FormAutoInput
  apiService={userService.getAutoCompleteUsers}
  searchParamKey='userName'
  displayField='userName'
  itemTemplate={(item) => `${item.userId} - ${item.userName}`}
  onChange={(e) => {
    if (e.selectedItem) {
      handleChange({ target: { name: 'userId', value: e.selectedItem.userId } })
      handleChange({ target: { name: 'userName', value: e.selectedItem.userName } })
    } else {
      handleChange({ target: { name: 'userName', value: e.value } })
    }
  }}
/>

// 검사코드 자동완성
<FormAutoInput
  apiService={testService.getAutoCompleteTestCodes}
  searchParamKey='testName'
  displayField='testName'
  itemTemplate={(item) => `${item.testCode} - ${item.testName}`}
  onChange={(e) => {
    if (e.selectedItem) {
      handleChange({ target: { name: 'testCode', value: e.selectedItem.testCode } })
      handleChange({ target: { name: 'testName', value: e.selectedItem.testName } })
    } else {
      handleChange({ target: { name: 'testName', value: e.value } })
    }
  }}
/>
```

---

### 2. 에러 처리

```tsx
const [error, setError] = useState('')

<FormAutoInput
  apiService={async (params) => {
    try {
      return await customerService.getAutoCompleteCustCdNm(params)
    } catch (err) {
      setError('자동완성 조회 중 오류가 발생했습니다.')
      throw err
    }
  }}
/>

{error && <div className="text-red-500">{error}</div>}
```

---

### 3. 로딩 상태 표시

```tsx
const [loading, setLoading] = useState(false)

<FormAutoInput
  apiService={async (params) => {
    setLoading(true)
    try {
      return await customerService.getAutoCompleteCustCdNm(params)
    } finally {
      setLoading(false)
    }
  }}
/>

{loading && <div>검색 중...</div>}
```

---

## 관련 파일

- **컴포넌트**: `src/components/shared/form/FormAutoInput.tsx`
- **서비스 예시**: `src/core/services/customer/customer.service.ts`
- **DTO 예시**: `src/core/dto/customer/customer.dto.ts`
- **사용 예시**: `src/pages/customer/Customer.tsx:68-83`

---

## 참고 문서

- [PrimeReact AutoComplete](https://primereact.org/autocomplete/)
- [component-guide.md](./component-guide.md)
- [hook-guide.md](./hook-guide.md)
- [useApi-vs-SWR-comparison.md](./useApi-vs-SWR-comparison.md)