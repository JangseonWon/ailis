# FormDlgSearch 사용 가이드

범용 다이얼로그 검색 컴포넌트인 `FormDlgSearch`를 사용하는 방법을 안내합니다.

## 기존 컴포넌트 마이그레이션

### 1. FormResourcesSearch → FormDlgSearch

**기존 코드:**
```tsx
import { FormResourcesSearch } from '@/components'

<FormResourcesSearch
  value={resourceId}
  onSelect={(resource) => {
    setResourceId(resource.resourceId)
    setAuthCode(resource.authCd)
  }}
/>
```

**변경 후:**
```tsx
import { FormDlgSearch } from '@/components'
import { DialogType } from '@enums/shared/common.enums'

<FormDlgSearch
  dialogType={DialogType.ResourcesSearchDlg}
  value={resourceId}
  displayValue={resourceId?.toString()}
  onSelect={(resource) => {
    setResourceId(resource.resourceId)
    setAuthCode(resource.authCd)
  }}
/>
```

### 2. FormDepartmentSearch → FormDlgSearch

**기존 코드:**
```tsx
import { FormDepartmentSearch } from '@/components'

<FormDepartmentSearch
  name="deptCd"
  value={formik.values.deptCd}
  onChange={formik.handleChange}
  onBlur={formik.handleBlur}
/>
```

**변경 후 (방법 1: API 함수 사용):**
```tsx
import { FormDlgSearch } from '@/components'
import { DialogType } from '@enums/shared/common.enums'
import departmentService from '@/core/services/system/department.service'

// API 조회 함수
const getDepartmentName = async (deptCd: string) => {
  if (!deptCd) return ''
  try {
    const res = await departmentService.getDepartmentDetail(deptCd)
    return res.data.deptNm
  } catch (error) {
    console.error('Failed to fetch department name:', error)
    return ''
  }
}

<FormDlgSearch
  dialogType={DialogType.DepartmentSearchDlg}
  name="deptCd"
  value={formik.values.deptCd}
  displayValue={getDepartmentName}
  onChange={formik.handleChange}
  onBlur={formik.handleBlur}
  valueField="deptCd"
  disabled
/>
```

**변경 후 (방법 2: 커스텀 훅 사용):**
```tsx
import { useDepartmentName } from '@/hooks/shared/useDepartmentName'

const deptName = useDepartmentName(formik.values.deptCd)

<FormDlgSearch
  dialogType={DialogType.DepartmentSearchDlg}
  name="deptCd"
  value={formik.values.deptCd}
  displayValue={deptName}
  onChange={formik.handleChange}
  onBlur={formik.handleBlur}
  valueField="deptCd"
  disabled
/>
```

### 3. FormUserSearch → FormDlgSearch

**기존 코드:**
```tsx
import { FormUserSearch } from '@/components'

<FormUserSearch
  name="userId"
  value={formik.values.userId}
  onChange={formik.handleChange}
  onBlur={formik.handleBlur}
/>
```

**변경 후:**
```tsx
import { FormDlgSearch } from '@/components'
import { DialogType } from '@enums/shared/common.enums'

<FormDlgSearch
  dialogType={DialogType.UserSearchDlg}
  name="userId"
  value={formik.values.userId}
  onChange={formik.handleChange}
  onBlur={formik.handleBlur}
  valueField="userId"
  disabled
/>
```

## 주요 기능

### 1. displayValue 옵션

#### 옵션 1: 문자열 직접 전달
```tsx
<FormDlgSearch
  dialogType={DialogType.UserSearchDlg}
  value={userId}
  displayValue="홍길동"  // 직접 표시
/>
```

#### 옵션 2: 동기 함수 (값 변환)
```tsx
<FormDlgSearch
  dialogType={DialogType.ResourcesSearchDlg}
  value={resourceId}
  displayValue={(id) => `Resource #${id}`}  // 변환해서 표시
/>
```

#### 옵션 3: 비동기 함수 (API 조회)
```tsx
<FormDlgSearch
  dialogType={DialogType.DepartmentSearchDlg}
  value={deptCd}
  displayValue={async (deptCd) => {
    const res = await departmentService.getDepartmentDetail(deptCd)
    return res.data.deptNm
  }}
/>
```

### 2. Formik 통합

```tsx
const formik = useFormik({
  initialValues: { deptCd: '', userId: '' },
  onSubmit: (values) => console.log(values),
})

<FormDlgSearch
  dialogType={DialogType.DepartmentSearchDlg}
  name="deptCd"                      // Formik 필드명
  value={formik.values.deptCd}       // Formik value
  onChange={formik.handleChange}     // Formik onChange
  onBlur={formik.handleBlur}         // Formik onBlur
  valueField="deptCd"                // 선택 시 저장할 필드
  displayValue={getDepartmentName}   // 표시할 이름
  disabled
/>
```

### 3. onSelect 커스터마이징

#### 단일 필드 저장
```tsx
<FormDlgSearch
  dialogType={DialogType.UserSearchDlg}
  value={userId}
  onSelect={(user) => setUserId(user.userId)}
/>
```

#### 여러 필드 저장
```tsx
<FormDlgSearch
  dialogType={DialogType.ResourcesSearchDlg}
  value={resourceId}
  onSelect={(resource) => {
    setResourceId(resource.resourceId)
    setAuthCode(resource.authCd)
    setResourceName(resource.resourceNm)
  }}
/>
```

#### Formik + 추가 필드 저장
```tsx
<FormDlgSearch
  dialogType={DialogType.DepartmentSearchDlg}
  name="deptCd"
  value={formik.values.deptCd}
  onChange={formik.handleChange}
  valueField="deptCd"
  onSelect={(dept) => {
    // valueField로 deptCd가 자동 저장되고
    // 추가로 다른 필드도 저장 가능
    formik.setFieldValue('deptNm', dept.deptNm)
    formik.setFieldValue('parentDeptCd', dept.parentDeptCd)
  }}
  displayValue={(deptCd) => getDepartmentName(deptCd)}
  disabled
/>
```

### 4. dialogProps로 필터 전달

```tsx
<FormDlgSearch
  dialogType={DialogType.UserSearchDlg}
  value={userId}
  dialogProps={{
    filters: { status: 'active', department: 'IT' },
    title: '활성 사용자 선택',
  }}
  onSelect={(user) => setUserId(user.userId)}
/>
```

## Props 정리

| Prop | 타입 | 필수 | 설명 |
|------|------|------|------|
| `dialogType` | `DialogType` | ✅ | 열릴 다이얼로그 타입 |
| `value` | `any` | ❌ | 현재 값 (ID, 코드 등) |
| `displayValue` | `string \| (value) => string \| Promise<string>` | ❌ | 표시할 텍스트 |
| `name` | `string` | ❌ | Formik 필드명 |
| `onChange` | `(e) => void` | ❌ | Formik onChange |
| `onBlur` | `(e) => void` | ❌ | Formik onBlur |
| `onSelect` | `(data) => void` | ❌ | 선택 시 콜백 |
| `valueField` | `string` | ❌ | 저장할 필드명 (Formik 사용 시) |
| `dialogProps` | `object` | ❌ | 다이얼로그에 전달할 추가 props |
| `disabled` | `boolean` | ❌ | 비활성화 여부 (기본: false) |

## 추천 패턴

### ✅ 권장: displayValue는 컴포넌트 외부에서 관리

```tsx
// 훅이나 유틸 함수로 분리
const useDepartmentName = (deptCd?: string) => {
  const [deptNm, setDeptNm] = useState('')

  useEffect(() => {
    if (deptCd) {
      departmentService.getDepartmentDetail(deptCd)
        .then(res => setDeptNm(res.data.deptNm))
        .catch(() => setDeptNm(''))
    } else {
      setDeptNm('')
    }
  }, [deptCd])

  return deptNm
}

// 사용
const deptNm = useDepartmentName(formik.values.deptCd)

<FormDlgSearch
  dialogType={DialogType.DepartmentSearchDlg}
  value={formik.values.deptCd}
  displayValue={deptNm}
  ...
/>
```

### ❌ 비권장: displayValue에 인라인 async 함수

```tsx
// 매 렌더링마다 새로운 함수 생성 → 불필요한 API 호출
<FormDlgSearch
  displayValue={async (deptCd) => {
    const res = await departmentService.getDepartmentDetail(deptCd)
    return res.data.deptNm
  }}
/>
```

## 마이그레이션 체크리스트

- [ ] `FormResourcesSearch` → `FormDlgSearch` 변경
- [ ] `FormDepartmentSearch` → `FormDlgSearch` 변경
- [ ] `FormUserSearch` → `FormDlgSearch` 변경
- [ ] displayValue를 위한 커스텀 훅 작성 (필요 시)
- [ ] 기존 컴포넌트 파일 삭제
- [ ] index.ts에서 export 업데이트