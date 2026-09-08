# PrimeReact DataTable 완전 가이드

## 목차
1. [개요](#개요)
2. [DataTable 기본 구조](#datatable-기본-구조)
3. [주요 Props](#주요-props)
4. [페이징 (Pagination)](#페이징-pagination)
5. [컬럼 (Column) 설정](#컬럼-column-설정)
6. [이벤트 핸들링](#이벤트-핸들링)
7. [프로젝트 사용 예시](#프로젝트-사용-예시)
8. [커스텀 컴포넌트](#커스텀-컴포넌트)
9. [성능 최적화](#성능-최적화)
10. [타입 정의](#타입-정의)

---

## 개요

PrimeReact DataTable은 테이블 형태의 데이터를 효율적으로 표시하고 관리하기 위한 강력한 컴포넌트입니다. 페이징, 정렬, 필터링, 편집, 선택 등 다양한 기능을 제공합니다.

### 주요 특징
- **반응형 레이아웃** 지원
- **서버사이드 페이징** 및 클라이언트사이드 페이징
- **실시간 편집** (Cell Edit, Row Edit)
- **다양한 선택 모드** (Single, Multiple, Cell Selection)
- **가상 스크롤링** (대용량 데이터 처리)
- **커스텀 템플릿** 지원
- **완전한 TypeScript** 지원

---

## DataTable 기본 구조

```jsx
import { DataTable } from 'primereact/datatable'
import { Column } from 'primereact/column'

const BasicDataTable = () => {
  const data = [
    { id: 1, name: '홍길동', email: 'hong@example.com' },
    { id: 2, name: '김철수', email: 'kim@example.com' }
  ]

  return (
    <DataTable value={data} dataKey="id">
      <Column field="name" header="이름" />
      <Column field="email" header="이메일" />
    </DataTable>
  )
}
```

### 핵심 구성 요소
- **DataTable**: 메인 컴포넌트
- **Column**: 각 컬럼 정의
- **value**: 표시할 데이터 배열
- **dataKey**: 각 행을 고유하게 식별하는 키

---

## 주요 Props

### 데이터 관련
```typescript
interface DataTableBaseProps<TValue> {
  // 기본 데이터
  value?: TValue[]                    // 표시할 데이터 배열
  dataKey?: string                    // 고유 식별자 필드명

  // 빈 데이터 처리
  emptyMessage?: string | ReactNode   // 데이터가 없을 때 메시지

  // 성능 최적화
  cellMemo?: boolean                  // 셀 메모이제이션 (기본: true)
  lazy?: boolean                      // 지연 로딩 (서버사이드 페이징용)
}
```

### 레이아웃 및 스타일
```typescript
interface LayoutProps {
  // 반응형
  responsiveLayout?: 'stack' | 'scroll'  // 반응형 레이아웃 모드
  breakpoint?: string                     // 반응형 중단점 (기본: '960px')

  // 스크롤
  scrollable?: boolean                    // 스크롤 가능 여부
  scrollHeight?: string                   // 스크롤 영역 높이

  // 컬럼 크기 조정
  resizableColumns?: boolean              // 컬럼 리사이즈 가능
  columnResizeMode?: 'fit' | 'expand'    // 리사이즈 모드

  // 기타
  showGridlines?: boolean                 // 그리드 라인 표시
  stripedRows?: boolean                   // 줄무늬 행 표시
}
```

### 선택 기능
```typescript
interface SelectionProps {
  // 선택 모드
  selectionMode?: 'single' | 'multiple' | 'checkbox' | 'radiobutton'

  // 선택된 값
  selection?: any | any[]

  // 선택 비교 방식
  compareSelectionBy?: 'equals' | 'deepEquals'

  // 셀 선택
  allowCellSelection?: boolean
  cellSelection?: boolean

  // 이벤트 핸들러
  onSelectionChange?(e: DataTableSelectionChangeEvent): void
}
```

---

## 페이징 (Pagination)

### 기본 페이징 설정
```jsx
const PaginatedTable = () => {
  const [data, setData] = useState([])
  const [totalRecords, setTotalRecords] = useState(0)
  const [first, setFirst] = useState(0)
  const [rows, setRows] = useState(10)

  return (
    <DataTable
      value={data}
      paginator
      first={first}
      rows={rows}
      totalRecords={totalRecords}
      onPage={(e) => {
        setFirst(e.first)
        setRows(e.rows)
      }}
      paginatorTemplate="FirstPageLink PrevPageLink PageLinks NextPageLink LastPageLink RowsPerPageDropdown"
      rowsPerPageOptions={[5, 10, 25, 50]}
    />
  )
}
```

### 페이징 관련 Props
```typescript
interface PaginationProps {
  // 페이징 활성화
  paginator?: boolean                 // 페이징 사용 여부
  lazy?: boolean                     // 서버사이드 페이징

  // 페이징 설정
  first?: number                     // 첫 번째 레코드 인덱스
  rows?: number                      // 페이지당 행 수
  totalRecords?: number              // 전체 레코드 수

  // 페이징 옵션
  rowsPerPageOptions?: number[]      // 페이지당 행 수 옵션
  alwaysShowPaginator?: boolean      // 항상 페이지네이터 표시

  // 템플릿
  paginatorTemplate?: PaginatorTemplate
  currentPageReportTemplate?: string // 현재 페이지 표시 템플릿

  // 이벤트
  onPage?(e: DataTablePageEvent): void
}
```

### 커스텀 페이지네이터 템플릿
```typescript
// customTemplate.tsx 예시
export const cstmTmpltPaginator = {
  layout: 'FirstPageLink PrevPageLink PageLinks NextPageLink LastPageLink RowsPerPageDropdown',

  FirstPageLink: (options: PaginatorFirstPageLinkOptions) => (
    <button className="..." onClick={options.onClick} disabled={options.disabled}>
      <MdFirstPage />
    </button>
  ),

  PageLinks: (options: PaginatorPageLinksOptions) => {
    const { view, currentPage, totalPages } = options
    const pageNumbers = []

    for (let i = view.startPage; i <= view.endPage; i++) {
      pageNumbers.push(i)
    }

    return (
      <span className="flex gap-1">
        {pageNumbers.map(pageNum => (
          <button
            key={pageNum}
            className={pageNum === currentPage ? 'bg-blue-500 text-white' : 'bg-gray-100'}
            onClick={options.onClick}
          >
            {pageNum + 1}
          </button>
        ))}
      </span>
    )
  }
}
```

---

## 컬럼 (Column) 설정

### 기본 컬럼 설정
```typescript
interface ColumnProps {
  // 필드 설정
  field?: string                      // 데이터 필드명
  header?: ReactNode                  // 헤더 텍스트
  footer?: ReactNode                  // 푸터 텍스트

  // 스타일
  style?: CSSProperties               // 인라인 스타일
  className?: string                  // CSS 클래스
  headerStyle?: CSSProperties         // 헤더 스타일
  bodyStyle?: CSSProperties           // 바디 스타일

  // 표시 옵션
  hidden?: boolean                    // 컬럼 숨김
  frozen?: boolean                    // 고정 컬럼
  alignFrozen?: 'left' | 'right'     // 고정 위치

  // 크기 조정
  resizable?: boolean                 // 리사이즈 가능
  reorderable?: boolean               // 재정렬 가능
}
```

### 정렬 가능한 컬럼
```jsx
<Column
  field="name"
  header="이름"
  sortable
  sortField="name"                    // 정렬에 사용할 필드
/>
```

### 필터 가능한 컬럼
```jsx
<Column
  field="email"
  header="이메일"
  filter
  filterPlaceholder="이메일 검색"
  filterMatchMode="contains"          // 필터 매치 모드
/>
```

### 편집 가능한 컬럼
```jsx
<Column
  field="name"
  header="이름"
  editor={(options) => (
    <InputText
      value={options.value}
      onChange={(e) => options.editorCallback(e.target.value)}
    />
  )}
/>
```

### 커스텀 바디 템플릿
```jsx
const actionBodyTemplate = (rowData) => {
  return (
    <div>
      <Button icon="pi pi-pencil" onClick={() => editRow(rowData)} />
      <Button icon="pi pi-trash" onClick={() => deleteRow(rowData)} />
    </div>
  )
}

<Column body={actionBodyTemplate} header="액션" />
```

### 컬럼 그룹화
```jsx
import { ColumnGroup } from 'primereact/columngroup'

const headerGroup = (
  <ColumnGroup>
    <Row>
      <Column header="사용자 정보" colSpan={2} />
      <Column header="연락처" colSpan={2} />
    </Row>
    <Row>
      <Column header="이름" />
      <Column header="부서" />
      <Column header="이메일" />
      <Column header="전화번호" />
    </Row>
  </ColumnGroup>
)

<DataTable headerColumnGroup={headerGroup}>
  <Column field="name" />
  <Column field="department" />
  <Column field="email" />
  <Column field="phone" />
</DataTable>
```

---

## 이벤트 핸들링

### 주요 이벤트 타입
```typescript
interface DataTableEvents {
  // 페이징 이벤트
  onPage?(event: DataTablePageEvent): void

  // 정렬 이벤트
  onSort?(event: DataTableSortEvent): void

  // 필터 이벤트
  onFilter?(event: DataTableFilterEvent): void

  // 선택 이벤트
  onSelectionChange?(event: DataTableSelectionChangeEvent): void
  onRowSelect?(event: DataTableRowSelectEvent): void
  onRowUnselect?(event: DataTableRowUnselectEvent): void

  // 행 이벤트
  onRowClick?(event: DataTableRowClickEvent): void
  onRowDoubleClick?(event: DataTableRowClickEvent): void
  onRowMouseEnter?(event: DataTableRowMouseEvent): void
  onRowMouseLeave?(event: DataTableRowMouseEvent): void

  // 편집 이벤트
  onRowEditInit?(event: DataTableRowEditEvent): void
  onRowEditSave?(event: DataTableRowEditEvent): void
  onRowEditCancel?(event: DataTableRowEditEvent): void
  onRowEditComplete?(event: DataTableRowEditCompleteEvent): void

  // 셀 이벤트
  onCellClick?(event: DataTableCellClickEvent): void
  onCellSelect?(event: DataTableCellSelectEvent): void
  onCellUnselect?(event: DataTableCellUnselectEvent): void
}
```

### 이벤트 사용 예시
```jsx
const handleRowClick = (event) => {
  console.log('클릭된 행 데이터:', event.data)
  console.log('행 인덱스:', event.index)
}

const handleSelectionChange = (event) => {
  console.log('선택된 항목:', event.value)
  setSelectedRows(event.value)
}

const handlePage = (event) => {
  console.log('페이지:', event.page)
  console.log('첫 번째 레코드:', event.first)
  console.log('행 수:', event.rows)

  // 서버에서 데이터 로드
  loadData(event.first, event.rows)
}

<DataTable
  onRowClick={handleRowClick}
  onSelectionChange={handleSelectionChange}
  onPage={handlePage}
/>
```

---

## 프로젝트 사용 예시

### ApiDataTable 사용 예시
```jsx
// src/pages/system/User.tsx
const UserManagement = () => {
  const [searchParam, setSearchParam] = useState({
    keyword: '',
    searchType: 'ALL'
  })

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '40px' },
      body: cstmClmnRowIndex,           // 행 번호 표시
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
    {
      header: '이메일',
      field: 'emailAddr',
      style: { width: '350px' },
    },
  ]

  return (
    <ApiDataTableSWR
      api={systemService.getUserList}
      columns={dtColumns}
      params={searchParam}
      selectionMode='single'
      isPaginator                       // 페이징 활성화
      scrollable                        // 스크롤 가능
      emptyMessage={customEmptyMessage()}
      topBtns={[
        {
          key: 'add',
          action: () => navigate('/system/UserDetail'),
        },
      ]}
      onSelectionChange={(e) => {
        navigate('/system/UserDetail')
      }}
    />
  )
}
```

### ApiDataTableSWR vs ApiDataTable 비교

| 특징 | ApiDataTableSWR | ApiDataTable |
|-----|----------------|--------------|
| 데이터 페칭 | SWR 훅 사용 | useApi 훅 사용 |
| 캐싱 | 자동 캐싱 | 수동 관리 |
| 리패칭 | 자동 백그라운드 업데이트 | 수동 호출 |
| 로딩 상태 | 내장 로딩 상태 | 직접 관리 |
| 오류 처리 | SWR 오류 처리 | useApi 오류 처리 |
| 편집 기능 | 제한적 | 완전 지원 |

---

## 커스텀 컴포넌트

### 프로젝트 커스텀 컴포넌트 분석

#### customTemplate.tsx
```typescript
// 헤더 템플릿
export const cstmTmpltHeader = (param: {
  title?: string
  isHideTotal?: boolean
  total?: number
  topBtns?: FormBtn[]
  onRefresh?: () => void
}) => (
  <div className='flex justify-between items-end'>
    <div className='flex gap-4'>
      {param.title && <PageSubTitle>{param.title}</PageSubTitle>}
      {!param.isHideTotal && (
        <p className='text-gray-550'>
          Total <span>{param.total}</span>건
        </p>
      )}
    </div>
    {param.topBtns && <FormBtns btnsList={param.topBtns} />}
  </div>
)

// 행 번호 표시
export const cstmClmnRowIndex = (dtData: any, dtOption: any) => (
  <span>{dtOption.rowIndex + 1}</span>
)

// 빈 메시지 템플릿
export const customEmptyMessage = (text?: string) => (
  <div className='flex min-h-[44rem] w-full items-center justify-center text-gray-600'>
    {text ? <span>{text}</span> : <span>데이터가 없습니다</span>}
  </div>
)
```

#### 편집 가능한 컬럼
```typescript
// customEditor.tsx
export const CommonInputEditor = (options: ColumnEditorOptions) => (
  <InputText
    value={options.value}
    onChange={(e) => options.editorCallback?.(e.target.value)}
  />
)

export const CommonSelectEditor = (
  options: ColumnEditorOptions,
  config: { options: SelectOpt[] }
) => (
  <Dropdown
    value={options.value}
    options={config.options}
    optionLabel="name"
    optionValue="code"
    onChange={(e) => options.editorCallback?.(e.value)}
  />
)
```

---

## 성능 최적화

### 메모이제이션 설정
```jsx
<DataTable
  cellMemo={true}                     // 셀 메모이제이션 활성화 (기본값)
  cellMemoProps={[                    // 메모이제이션 체크할 props
    'rowData',
    'field',
    'index',
    'editing'
  ]}
  cellMemoPropsDepth={1}              // 깊이 비교 레벨
/>
```

### 가상 스크롤링
```jsx
<DataTable
  scrollable
  scrollHeight="400px"
  virtualScrollerOptions={{
    lazy: true,                       // 지연 로딩
    onLazyLoad: loadData,            // 데이터 로드 콜백
    loading: loading,                 // 로딩 상태
    showLoader: true,                 // 로더 표시
    numToleratedItems: 10,           // 버퍼 아이템 수
    itemSize: 46                     // 아이템 높이
  }}
/>
```

### 대용량 데이터 처리
```jsx
const LargeDataTable = () => {
  const [lazyParams, setLazyParams] = useState({
    first: 0,
    rows: 50,
    page: 0
  })

  const loadLazyData = useCallback(async (params) => {
    try {
      const response = await api.getData({
        page: params.page,
        size: params.rows,
        // 정렬, 필터 파라미터 추가
        sort: params.sortField,
        order: params.sortOrder === 1 ? 'asc' : 'desc'
      })

      setData(response.content)
      setTotalRecords(response.totalElements)
    } catch (error) {
      console.error('데이터 로드 실패:', error)
    }
  }, [])

  return (
    <DataTable
      value={data}
      lazy                            // 지연 로딩 활성화
      paginator
      first={lazyParams.first}
      rows={lazyParams.rows}
      totalRecords={totalRecords}
      onPage={(e) => {
        setLazyParams(e)
        loadLazyData(e)
      }}
      onSort={(e) => {
        setLazyParams({...lazyParams, ...e})
        loadLazyData({...lazyParams, ...e})
      }}
    />
  )
}
```

---

## 타입 정의

### 주요 인터페이스
```typescript
// 데이터 배열 타입
type DataTableValueArray = readonly any[]
type DataTableValue = any

// 페이징 이벤트
interface DataTablePageEvent {
  originalEvent: SyntheticEvent
  first: number                       // 첫 번째 레코드 인덱스
  rows: number                        // 페이지당 행 수
  page: number                        // 현재 페이지 번호
  pageCount: number                   // 전체 페이지 수
}

// 정렬 이벤트
interface DataTableSortEvent {
  originalEvent: SyntheticEvent
  sortField: string                   // 정렬 필드
  sortOrder: 1 | -1 | null           // 정렬 순서 (1: ASC, -1: DESC)
  multiSortMeta: DataTableSortMeta[]  // 다중 정렬 메타데이터
}

// 선택 변경 이벤트
interface DataTableSelectionChangeEvent<TValue extends DataTableValueArray> {
  originalEvent: SyntheticEvent
  value: DataTableSelectionMode extends 'single'
    ? DataTableValue
    : TValue
  type: 'row' | 'cell' | 'checkbox' | 'all'
}

// 행 이벤트
interface DataTableRowEvent {
  originalEvent: SyntheticEvent
  data: DataTableValue                // 행 데이터
  index?: number                      // 행 인덱스
}

// 컬럼 정렬 메타데이터
interface DataTableSortMeta {
  field: string                       // 정렬 필드명
  order: 1 | 0 | -1 | null | undefined  // 정렬 순서
}

// 필터 메타데이터
interface DataTableFilterMetaData {
  value: any                          // 필터 값
  matchMode: FilterMatchMode          // 필터 매치 모드
}

interface DataTableFilterMeta {
  [key: string]: DataTableFilterMetaData | DataTableOperatorFilterMetaData
}
```

### FilterMatchMode 열거형
```typescript
type FilterMatchMode =
  | 'startsWith'      // 시작하는 문자
  | 'contains'        // 포함하는 문자
  | 'notContains'     // 포함하지 않는 문자
  | 'endsWith'        // 끝나는 문자
  | 'equals'          // 같음
  | 'notEquals'       // 같지 않음
  | 'in'              // 포함됨 (배열)
  | 'notIn'           // 포함되지 않음 (배열)
  | 'lt'              // 미만
  | 'lte'             // 이하
  | 'gt'              // 초과
  | 'gte'             // 이상
  | 'between'         // 사이
  | 'dateIs'          // 날짜가 같음
  | 'dateIsNot'       // 날짜가 같지 않음
  | 'dateBefore'      // 날짜가 이전
  | 'dateAfter'       // 날짜가 이후
  | 'custom'          // 커스텀
```

### 프로젝트 커스텀 타입
```typescript
// Page 타입 (Spring Pageable 응답)
interface Page<T> {
  content: T[]                        // 데이터 배열
  number: number                      // 현재 페이지 번호 (0부터 시작)
  size: number                        // 페이지 크기
  totalElements: number               // 전체 요소 수
  totalPages: number                  // 전체 페이지 수
  first: boolean                      // 첫 번째 페이지 여부
  last: boolean                       // 마지막 페이지 여부
}

// FormBtn 타입 (상단 버튼)
interface FormBtn {
  key: string                         // 버튼 키
  action: () => void                  // 클릭 액션
  label?: string                      // 버튼 라벨
  icon?: string                       // 아이콘
  disabled?: boolean                  // 비활성화 여부
}

// EditorColumnProps (편집 가능한 컬럼)
interface EditorColumnProps extends ColumnProps {
  editorType?: 'input' | 'select'    // 에디터 타입
  editorOptions?: SelectOpt[]         // 선택 옵션 (select용)
}
```

---

## 결론

PrimeReact DataTable은 매우 강력하고 유연한 테이블 컴포넌트입니다. 본 가이드에서 다룬 내용을 통해:

1. **기본 사용법**부터 **고급 기능**까지 단계적으로 학습
2. **실제 프로젝트 사례**를 통한 실무 적용 방법 이해
3. **성능 최적화** 기법으로 대용량 데이터 처리
4. **TypeScript** 타입 정의로 타입 안전성 확보

프로젝트에서 DataTable을 효과적으로 활용하여 사용자 친화적인 데이터 관리 인터페이스를 구축할 수 있습니다.

### 추가 참고자료
- [PrimeReact 공식 문서](https://www.primereact.org/datatable/)
- [프로젝트 ApiDataTable 구현체](../src/components/shared/datatable/)
- [실제 사용 예시](../src/pages/system/User.tsx)