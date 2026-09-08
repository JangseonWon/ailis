# Bo-ui 컴포넌트 가이드

## 목차
1. [레이아웃 컴포넌트](#레이아웃-컴포넌트)
2. [폼 컴포넌트](#폼-컴포넌트)
3. [버튼 컴포넌트](#버튼-컴포넌트)
4. [데이터 테이블 컴포넌트](#데이터-테이블-컴포넌트)
5. [트리 컴포넌트](#트리-컴포넌트)
6. [다이얼로그 컴포넌트](#다이얼로그-컴포넌트)
7. [복합 컴포넌트](#복합-컴포넌트)
8. [아이콘 컴포넌트](#아이콘-컴포넌트)

---

## 레이아웃 컴포넌트

### PageTitle
페이지 상단 타이틀 영역을 표시합니다.

**위치**: `components/shared/layout/PageTitle.tsx`

**Props**:
```typescript
interface PageTitleProps {
  pageTitle: string
}
```

**사용 예제**:
```tsx
<PageTitle pageTitle="사용자 관리" />
```

---

### PageContent
페이지 본문 컨테이너입니다. 목록형/상세형 레이아웃을 제공합니다.

**위치**: `components/shared/layout/PageContent.tsx`

**Props**:
```typescript
interface PageContentProps {
  type: 'list' | 'detail'
  children: React.ReactNode
}
```

**사용 예제**:
```tsx
<PageContent type='list'>
  {/* 목록 페이지 콘텐츠 */}
</PageContent>

<PageContent type='detail'>
  {/* 상세 페이지 콘텐츠 */}
</PageContent>
```

---

### PageSubTitle
페이지 내 서브 타이틀을 표시합니다.

**위치**: `components/shared/layout/PageSubTitle.tsx`

**Props**:
```typescript
interface PageSubTitleProps {
  title: string
  required?: boolean
}
```

**사용 예제**:
```tsx
<PageSubTitle title="기본 정보" required />
```

---

### LoadingLayer
전체 화면 로딩 인디케이터입니다.

**위치**: `components/shared/layout/LoadingLayer.tsx`

**사용 예제**:
```tsx
{isLoading && <LoadingLayer />}
```

---

## 폼 컴포넌트

### Form
폼 컨테이너 컴포넌트입니다.

**위치**: `components/shared/form/Form.tsx`

**사용 예제**:
```tsx
<Form>
  <FormRow>
    {/* 폼 필드들 */}
  </FormRow>
</Form>
```

---

### FormRow
폼 필드의 행을 구성합니다.

**위치**: `components/shared/form/FormRow.tsx`

**Props**:
```typescript
interface FormRowProps {
  children: React.ReactNode
  className?: string
}
```

**사용 예제**:
```tsx
<FormRow>
  <FormField label="사용자명">
    <FormInput name="userName" />
  </FormField>
  <FormField label="이메일">
    <FormInput name="email" />
  </FormField>
</FormRow>
```

---

### FormField
개별 폼 필드를 구성합니다. 라벨과 입력 필드를 포함합니다.

**위치**: `components/shared/form/FormField.tsx`

**Props**:
```typescript
interface FormFieldProps {
  label: string
  required?: boolean
  children: React.ReactNode
  className?: string
}
```

**사용 예제**:
```tsx
<FormField label="사용자명" required>
  <FormInput name="userName" value={values.userName} onChange={handleChange} />
</FormField>
```

---

### FormInput
기본 텍스트 입력 필드입니다. (PrimeReact InputText 래퍼)

**위치**: `components/shared/form/FormInput.tsx`

**Props**: PrimeReact InputTextProps 상속
```typescript
interface FormInputProps extends InputTextProps {
  size?: string
  className?: string
}
```

**사용 예제**:
```tsx
<FormInput
  name='keyword'
  placeholder='검색어를 입력하세요'
  value={values.keyword}
  onChange={handleChange}
  disabled={false}
/>
```

---

### FormSelect
드롭다운 선택 컴포넌트입니다. (PrimeReact Dropdown 래퍼)

**위치**: `components/shared/form/FormSelect.tsx`

**Props**:
```typescript
interface FormSelectProps {
  name: string
  options: Array<{ name: string | number; code: string }>
  value?: any
  onChange: (e: any) => void
  placeholder?: string
  disabled?: boolean
}
```

**사용 예제**:
```tsx
const searchTypeOptions = [
  { name: SearchType.ALL, code: '전체' },
  { name: SearchType.USER_NAME, code: '사용자명' },
]

<FormSelect
  name='searchType'
  options={searchTypeOptions}
  value={searchTypeOptions.find(o => o.name === values.searchType)}
  onChange={handleSearchTypeChange}
  placeholder='선택하세요'
/>
```

---

### FormDate
날짜 선택 컴포넌트입니다. (PrimeReact Calendar 래퍼)

**위치**: `components/shared/form/FormDate.tsx`

**Props**:
```typescript
interface FormDateProps {
  name: string
  value?: Date
  onChange: (e: any) => void
  placeholder?: string
  dateFormat?: string
  showIcon?: boolean
}
```

**사용 예제**:
```tsx
<FormDate
  name='startDate'
  value={values.startDate}
  onChange={handleChange}
  dateFormat='yy-mm-dd'
  showIcon
/>
```

---

### FormRadioGroups
라디오 버튼 그룹입니다.

**위치**: `components/shared/form/FormRadioGroups.tsx`

**Props**:
```typescript
interface FormRadioGroupsProps {
  name: string
  options: Array<{ label: string; value: string }>
  value: string
  onChange: (e: any) => void
}
```

**사용 예제**:
```tsx
<FormRadioGroups
  name='useYn'
  options={[
    { label: '사용', value: 'Y' },
    { label: '미사용', value: 'N' },
  ]}
  value={values.useYn}
  onChange={handleChange}
/>
```

---

### FormText
읽기 전용 텍스트 표시 필드입니다.

**위치**: `components/shared/form/FormText.tsx`

**Props**:
```typescript
interface FormTextProps {
  text: string
  className?: string
}
```

**사용 예제**:
```tsx
<FormField label="등록일시">
  <FormText text={formatDate(data.createdAt)} />
</FormField>
```

---

### FormFileInput
파일 업로드 입력 필드입니다.

**위치**: `components/shared/form/FormFileInput.tsx`

**Props**:
```typescript
interface FormFileInputProps {
  name: string
  onChange: (e: React.ChangeEvent<HTMLInputElement>) => void
  accept?: string
  multiple?: boolean
}
```

**사용 예제**:
```tsx
<FormFileInput
  name='attachments'
  onChange={handleFileChange}
  accept='.pdf,.jpg,.png'
  multiple
/>
```

---

## 버튼 컴포넌트

### SearchFormBtns
검색 폼용 버튼 그룹입니다. (초기화 + 조회)

**위치**: `components/shared/button/SearchFormBtns.tsx`

**Props**:
```typescript
interface SearchFormBtnsProps {
  initialize: () => void
  submitForm: () => void
}
```

**사용 예제**:
```tsx
<SearchFormBtns
  initialize={handleInitializeSearch}
  submitForm={submitForm}
/>
```

---

### FormBtns
일반 폼용 버튼 그룹입니다. (취소 + 저장/수정)

**위치**: `components/shared/button/FormBtns.tsx`

**Props**:
```typescript
interface FormBtnsProps {
  cancel: () => void
  submit: () => void
  btnText?: string  // '저장' | '수정'
}
```

**사용 예제**:
```tsx
<FormBtns
  cancel={handleCancel}
  submit={handleSubmit}
  btnText='저장'
/>
```

---

### PageFormBtns
페이지 하단 버튼 그룹입니다. (목록 + 저장/수정 + 삭제)

**위치**: `components/shared/button/PageFormBtns.tsx`

**Props**:
```typescript
interface PageFormBtnsProps {
  list: () => void
  submit: () => void
  delete?: () => void
  btnText?: string
}
```

**사용 예제**:
```tsx
<PageFormBtns
  list={handleGoToList}
  submit={handleSubmit}
  delete={handleDelete}
  btnText='수정'
/>
```

---

## 데이터 테이블 컴포넌트

### ApiDataTableSWR
SWR 기반 자동 데이터 페칭 테이블입니다. params가 변경되면 자동으로 데이터를 다시 조회합니다.

**위치**: `components/shared/datatable/ApiDataTableSWR.tsx`

**Props**:
```typescript
interface ApiDataTableSWRProps {
  api: (params: any) => Promise<AxiosResponse>
  columns: EditorColumnProps[]
  dataKey: string
  params?: any
  selectionMode?: 'single' | 'multiple'
  topBtns?: FormBtn[]
  isPaginator?: boolean
  scrollable?: boolean
  onSelectionChange?: (e: any) => void
  emptyMessage?: React.ReactNode
}
```

**사용 예제**:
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
  emptyMessage={customEmptyMessage()}
/>
```

**컬럼 정의 예제**:
```tsx
const dtColumns: EditorColumnProps[] = useMemo(() => [
  {
    header: 'NO',
    style: { width: '40px' },
    body: cstmClmnRowIndex,  // 행 번호 표시
  },
  {
    header: '사용자 아이디',
    field: 'userId',
    style: { width: '150px' },
  },
  {
    header: '사용자명',
    field: 'userNm',
    style: { width: '150px' },
  },
], [])
```

---

### ApiDataTable
일반 Axios 기반 데이터 테이블입니다.

**위치**: `components/shared/datatable/ApiDataTable.tsx`

**Props**:
```typescript
interface ApiDataTableProps {
  api: (params: any) => Promise<AxiosResponse>
  columns: EditorColumnProps[]
  dataKey: string
  params?: any
  selectionMode?: 'single' | 'multiple'
  topBtns?: FormBtn[]
  isPaginator?: boolean
  scrollable?: boolean
  onSelectionChange?: (e: any) => void
  emptyMessage?: React.ReactNode
}
```

**사용 예제**:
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

---

### DataTableTopBtns
데이터 테이블 상단 버튼 영역입니다.

**위치**: `components/shared/datatable/DataTableTopBtns.tsx`

**Props**:
```typescript
interface FormBtn {
  key: 'add' | 'delete' | 'custom'
  action: () => void
  label?: string
}

interface DataTableTopBtnsProps {
  topBtns: FormBtn[]
}
```

**사용 예제**:
```tsx
const topBtns: FormBtn[] = useMemo(() => [
  { key: 'add', action: handleAdd },
  { key: 'delete', action: handleDelete },
  { key: 'custom', action: handleCustomAction, label: '엑셀 다운로드' },
], [])

<DataTableTopBtns topBtns={topBtns} />
```

---

### 커스텀 컬럼 템플릿

**위치**: `components/shared/datatable/customTemplate.tsx`

**제공 함수**:
```typescript
// 행 번호 표시
cstmClmnRowIndex(data: any, options: any)

// 빈 메시지
customEmptyMessage(message?: string)
```

**사용 예제**:
```tsx
import { cstmClmnRowIndex, customEmptyMessage } from '@components/shared/datatable/customTemplate'

const dtColumns = [
  {
    header: 'NO',
    body: cstmClmnRowIndex,
  },
]

<ApiDataTableSWR
  emptyMessage={customEmptyMessage('검색 결과가 없습니다.')}
/>
```

---

### 커스텀 에디터

**위치**: `components/shared/datatable/customEditor.tsx`

테이블 인라인 편집용 커스텀 에디터들을 제공합니다.

---

## 트리 컴포넌트

### ApiTreeV2
API 기반 트리 컴포넌트입니다.

**위치**: `components/shared/tree/ApiTreeV2.tsx`

**Props**:
```typescript
interface ApiTreeV2Props {
  api: () => Promise<AxiosResponse<any[]>>
  onSuccess?: (data: any[]) => void
  onNodeClick?: (node: any) => void
  selectedNodeKey?: string
}
```

**사용 예제**:
```tsx
<ApiTreeV2
  api={systemService.getDepartmentTree}
  onSuccess={handleTreeLoaded}
  onNodeClick={handleNodeSelect}
  selectedNodeKey={selectedNode?.key}
/>
```

---

### TreeMenu
정적 트리 메뉴 컴포넌트입니다.

**위치**: `components/shared/tree/TreeMenu.tsx`

**Props**:
```typescript
interface TreeMenuProps {
  data: TreeNode[]
  onNodeClick?: (node: TreeNode) => void
  selectedKey?: string
}
```

**사용 예제**:
```tsx
const treeData = [
  {
    key: '1',
    label: '루트',
    children: [
      { key: '1-1', label: '자식1' },
      { key: '1-2', label: '자식2' },
    ]
  }
]

<TreeMenu
  data={treeData}
  onNodeClick={handleNodeClick}
  selectedKey={selectedKey}
/>
```

---

## 다이얼로그 컴포넌트

### useDialog 훅
다이얼로그를 관리하는 훅입니다.

**위치**: `hooks/shared/useDialog.ts`

**사용 예제**:
```tsx
const { openDialog, closeDialog } = useDialog()

// 다이얼로그 열기
const handleOpenUserSearch = () => {
  openDialog('UserSearchDlg', {
    onConfirm: (selectedUser) => {
      console.log('선택된 사용자:', selectedUser)
      closeDialog()
    }
  })
}
```

---

### UserSearchDlg
사용자 검색 다이얼로그입니다.

**위치**: `components/shared/dialog/UserSearchDlg.tsx`

**Props**:
```typescript
interface UserSearchDlgProps {
  onConfirm: (user: User) => void
}
```

**사용 예제**:
```tsx
openDialog('UserSearchDlg', {
  onConfirm: (selectedUser) => {
    setValues({ ...values, userId: selectedUser.userId })
  }
})
```

---

### DepartmentSearchDlg
부서 검색 다이얼로그입니다.

**위치**: `components/shared/dialog/DepartmentSearchDlg.tsx`

**Props**:
```typescript
interface DepartmentSearchDlgProps {
  onConfirm: (department: Department) => void
}
```

**사용 예제**:
```tsx
openDialog('DepartmentSearchDlg', {
  onConfirm: (selectedDept) => {
    setValues({ ...values, deptId: selectedDept.deptId })
  }
})
```

---

### CustomDlg
커스텀 다이얼로그입니다. 동적 콘텐츠를 표시할 수 있습니다.

**위치**: `components/shared/dialog/CustomDlg.tsx`

**Props**:
```typescript
interface CustomDlgProps {
  title: string
  content: React.ReactNode
  onConfirm?: () => void
  onCancel?: () => void
}
```

**사용 예제**:
```tsx
openDialog('CustomDlg', {
  title: '확인',
  content: <div>삭제하시겠습니까?</div>,
  onConfirm: () => {
    handleDelete()
    closeDialog()
  }
})
```

---

### CodeDetailDlg
코드 상세 다이얼로그입니다.

**위치**: `components/shared/dialog/CodeDetailDlg.tsx`

---

### MenuDetailDlg
메뉴 상세 다이얼로그입니다.

**위치**: `components/shared/dialog/MenuDetailDlg.tsx`

---

### ResourcesSearchDlg
리소스 검색 다이얼로그입니다.

**위치**: `components/shared/dialog/ResourcesSearchDlg.tsx`

---

### TestSearchDlg
검사 검색 다이얼로그입니다.

**위치**: `components/shared/dialog/TestSearchDlg.tsx`

---

## 복합 컴포넌트

### FormUserSearch
사용자 검색 입력 그룹 (입력 필드 + 검색 버튼)

**위치**: `components/shared/group/FormUserSearch.tsx`

**Props**:
```typescript
interface FormUserSearchProps {
  name: string
  value: string
  onChange: (userId: string, userName: string) => void
  placeholder?: string
}
```

**사용 예제**:
```tsx
<FormUserSearch
  name='assignedUserId'
  value={values.assignedUserName}
  onChange={(userId, userName) => {
    setValues({ ...values, assignedUserId: userId, assignedUserName: userName })
  }}
  placeholder='사용자를 선택하세요'
/>
```

---

### FormDepartmentSearch
부서 검색 입력 그룹

**위치**: `components/shared/group/FormDepartmentSearch.tsx`

**사용 패턴**: FormUserSearch와 동일

---

### FormResourcesSearch
리소스 검색 입력 그룹

**위치**: `components/shared/group/FormResourcesSearch.tsx`

**사용 패턴**: FormUserSearch와 동일

---

### FormAddress
주소 입력 그룹 (우편번호 + 주소 + 상세주소)

**위치**: `components/shared/group/FormAddress.tsx`

**Props**:
```typescript
interface FormAddressProps {
  zipCode: string
  address: string
  detailAddress: string
  onChange: (zipCode: string, address: string, detailAddress: string) => void
}
```

**사용 예제**:
```tsx
<FormAddress
  zipCode={values.zipCode}
  address={values.address}
  detailAddress={values.detailAddress}
  onChange={(zipCode, address, detailAddress) => {
    setValues({ ...values, zipCode, address, detailAddress })
  }}
/>
```

---

### FormPhoneNum
전화번호 입력 그룹 (3개 필드)

**위치**: `components/shared/group/FormPhoneNum.tsx`

**Props**:
```typescript
interface FormPhoneNumProps {
  value: string  // 예: '010-1234-5678'
  onChange: (phoneNum: string) => void
}
```

**사용 예제**:
```tsx
<FormPhoneNum
  value={values.phoneNum}
  onChange={(phoneNum) => {
    setValues({ ...values, phoneNum })
  }}
/>
```

---

### FormChips
태그 입력 그룹 (Chips)

**위치**: `components/shared/group/FormChips.tsx`

**Props**:
```typescript
interface FormChipsProps {
  name: string
  value: string[]
  onChange: (chips: string[]) => void
  placeholder?: string
}
```

**사용 예제**:
```tsx
<FormChips
  name='tags'
  value={values.tags}
  onChange={(tags) => {
    setValues({ ...values, tags })
  }}
  placeholder='태그를 입력하고 Enter를 누르세요'
/>
```

---

## 아이콘 컴포넌트

커스텀 SVG 아이콘 컴포넌트들입니다.

**위치**: `components/shared/icons/`

**제공 아이콘**:
- `User`: 사용자 아이콘
- `Users`: 사용자 그룹 아이콘
- `Search`: 검색 아이콘
- `Close`: 닫기 아이콘
- `CloseSmall`: 작은 닫기 아이콘
- `Bell`: 알림 아이콘
- `Building`: 건물 아이콘
- `Clock`: 시계 아이콘
- `File`: 파일 아이콘
- `Lock`: 잠금 아이콘
- `PaperClip`: 첨부 아이콘
- `ChevronDown`: 아래 화살표
- `Bars`: 메뉴 바 아이콘
- `ObjectColumns`: 컬럼 아이콘

**사용 예제**:
```tsx
import { User, Search, Bell } from '@components/shared/icons'

<User className='w-6 h-6 text-gray-600' />
<Search className='w-5 h-5' />
<Bell className='w-6 h-6 text-red-500' />
```

---

## 컴포넌트 임포트 가이드

### 단일 임포트
```tsx
import FormInput from '@components/shared/form/FormInput'
import PageTitle from '@components/shared/layout/PageTitle'
```

### 통합 임포트 (권장)
```tsx
import {
  PageTitle,
  PageContent,
  Form,
  FormRow,
  FormField,
  FormInput,
  FormSelect,
  SearchFormBtns,
  ApiDataTableSWR,
} from '@components/index'
```

---

## 컴포넌트 개발 규칙

### 1. Props 타입 정의
```tsx
interface ComponentProps {
  required: string
  optional?: number
  callback?: (value: any) => void
}

function Component({ required, optional = 0, callback }: ComponentProps) {
  // ...
}
```

### 2. 기본값 설정
```tsx
function Component({ size = 'medium', disabled = false }: ComponentProps) {
  // ...
}
```

### 3. 이벤트 핸들러 네이밍
- `onXxx`: 외부에서 전달받는 이벤트 핸들러
- `handleXxx`: 내부 이벤트 핸들러

```tsx
interface Props {
  onChange?: (value: string) => void  // 외부
}

function Component({ onChange }: Props) {
  const handleInputChange = (e: any) => {  // 내부
    onChange?.(e.target.value)
  }

  return <input onChange={handleInputChange} />
}
```

### 4. 재사용 가능한 컴포넌트
- 하나의 책임만 가지도록 설계
- Props로 커스터마이징 가능하게
- 기본 스타일 제공, className으로 확장 가능

```tsx
function Button({ className = '', ...props }: ButtonProps) {
  return (
    <button
      className={`px-4 py-2 bg-blue-500 text-white ${className}`}
      {...props}
    />
  )
}
```

---

**문서 버전**: 1.1
**최종 수정일**: 2025-12-05