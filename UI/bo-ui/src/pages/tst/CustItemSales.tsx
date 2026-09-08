import {
  CUST_ITEM_SALES_COLUMNS,
  CustItemSalesColumnMeta,
  CustItemSalesResponse,
  CustItemSalesSearchParam,
  FILTERABLE_COLUMNS,
  FilterCondition,
  FilterOperator,
  OPERATOR_OPTIONS,
} from '@/core/dto/tst/custItemSales.dto'
import custItemSalesService from '@/core/services/tst/custItemSales.service'
import tstCateService from '@/core/services/tst/tstCate.service'
import { ApiDataTable, PageContent, PageTitle } from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { Chip } from 'primereact/chip'
import { ColumnProps } from 'primereact/column'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { useEffect, useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'

const fmtDate = (val: string | null | undefined) => val?.substring(0, 10) ?? ''
const fmtDatetime = (val: string | null | undefined) => {
  if (!val) return ''
  const d = new Date(val)
  const p = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

function Page() {
  const pageTitle = '거래처별 품목별 매출 조회'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const { getSystemCodeName } = useSystemCode(['TC', 'CSTP', 'RQDV'])

  // 소분류 코드 → 이름 맵 (전체 중분류 한 번 로드)
  const [mediumCateMap, setMediumCateMap] = useState<Record<string, string>>({})
  useEffect(() => {
    tstCateService.getCategoriesByLargeCategory().then(res => {
      const map: Record<string, string> = {}
      res.data.forEach(item => {
        if (item.tstMediumCateCd && item.cateNm) {
          map[item.tstMediumCateCd] = item.cateNm
        }
      })
      setMediumCateMap(map)
    })
  }, [])

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  // ===== 필터 상태 =====
  const [selectedColumn, setSelectedColumn] =
    useState<CustItemSalesColumnMeta | null>(null)
  const [selectedOperator, setSelectedOperator] =
    useState<FilterOperator | null>(null)
  const [filterValue, setFilterValue] = useState('')
  const [appliedFilters, setAppliedFilters] = useState<FilterCondition[]>([])

  const operatorOptions = useMemo(
    () => (selectedColumn ? OPERATOR_OPTIONS[selectedColumn.type] : []),
    [selectedColumn]
  )

  const handleColumnChange = (col: CustItemSalesColumnMeta) => {
    setSelectedColumn(col)
    setSelectedOperator(null)
    setFilterValue('')
  }

  const handleApplyFilter = () => {
    if (!selectedColumn || !selectedOperator || filterValue.trim() === '') return

    const newFilter: FilterCondition = {
      field: selectedColumn.field,
      operator: selectedOperator,
      value: filterValue.trim(),
    }

    // 같은 field + operator 조합은 덮어씀 (중복 방지)
    setAppliedFilters(prev => {
      const idx = prev.findIndex(
        f => f.field === newFilter.field && f.operator === newFilter.operator
      )
      if (idx >= 0) {
        const copy = [...prev]
        copy[idx] = newFilter
        return copy
      }
      return [...prev, newFilter]
    })

    setFilterValue('')
  }

  const handleRemoveFilter = (index: number) => {
    setAppliedFilters(prev => prev.filter((_, i) => i !== index))
  }

  const searchParam: CustItemSalesSearchParam = useMemo(
    () => ({ filters: appliedFilters }),
    [appliedFilters]
  )

  // ===== 엑셀 다운로드 =====
  const handleExcelDownload = async () => {
    const res = await custItemSalesService.downloadExcel({ filters: appliedFilters })
    const url = window.URL.createObjectURL(res.data)
    const link = document.createElement('a')
    link.href = url
    link.download = `거래처별품목별매출_${new Date().toISOString().substring(0, 10)}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
  }

  // ===== 필터 칩 라벨 =====
  const getFilterChipLabel = (f: FilterCondition) => {
    const col = CUST_ITEM_SALES_COLUMNS.find(c => c.field === f.field)
    const colHeader = col?.header ?? f.field
    const opOpts = col ? OPERATOR_OPTIONS[col.type] : []
    const opLabel = opOpts.find(o => o.value === f.operator)?.label ?? f.operator
    return `${colHeader} ${opLabel} "${f.value}"`
  }

  // ===== 테이블 컬럼 =====
  const dtColumns: ColumnProps[] = [
    {
      header: 'No',
      style: { width: '50px' },
      body: (_rowData: CustItemSalesResponse, { rowIndex }: { rowIndex: number }) =>
        rowIndex + 1,
    },
    {
      header: '지놈의뢰번호',
      field: 'genomeCustTstReqNo',
      style: { width: '160px' },
      sortable: false,
    },
    {
      header: '의뢰번호',
      field: 'tstReqNo',
      style: { width: '90px' },
      sortable: true,
    },
    {
      header: '의뢰일자',
      field: 'tstReqDt',
      style: { width: '100px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) => fmtDate(rowData.tstReqDt),
    },
    {
      header: '지놈종목코드',
      field: 'tstCd',
      style: { width: '110px' },
      sortable: true,
    },
    {
      header: '종목코드',
      field: 'custTstCd',
      style: { width: '90px' },
      sortable: false,
    },
    {
      header: '종목명',
      field: 'tstNm',
      style: { width: '180px' },
      sortable: true,
    },
    {
      header: '대분류',
      field: 'tstLargeCateCd',
      style: { width: '90px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) =>
        getSystemCodeName('TC', rowData.tstLargeCateCd ?? undefined),
    },
    {
      header: '소분류',
      field: 'tstMediumCateCd',
      style: { width: '90px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) =>
        rowData.tstMediumCateCd
          ? (mediumCateMap[rowData.tstMediumCateCd] ?? rowData.tstMediumCateCd)
          : '',
    },
    {
      header: '급여구분',
      field: 'insuApplyCd',
      style: { width: '80px' },
      sortable: true,
    },
    {
      header: '영업소코드',
      field: 'bzoffiCd',
      style: { width: '90px' },
      sortable: false,
    },
    {
      header: '지점',
      field: 'branchNm',
      style: { width: '90px' },
      sortable: false,
    },
    {
      header: '영업소명',
      field: 'bzoffiNm',
      style: { width: '100px' },
      sortable: false,
    },
    {
      header: '거래처코드',
      field: 'custCd',
      style: { width: '100px' },
      sortable: true,
    },
    {
      header: '거래처명',
      field: 'custNm',
      style: { width: '140px' },
      sortable: false,
    },
    {
      header: '담당자명',
      field: 'empUserNm',
      style: { width: '80px' },
      sortable: false,
    },
    {
      header: '담당자연락처',
      field: 'empUserTelNo',
      style: { width: '120px' },
      sortable: false,
    },
    {
      header: '유형',
      field: 'custTypeCd',
      style: { width: '80px' },
      sortable: false,
      body: (rowData: CustItemSalesResponse) =>
        getSystemCodeName('CSTP', rowData.custTypeCd ?? undefined),
    },
    {
      header: '청구수가',
      field: 'demandCharge',
      style: { width: '90px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) =>
        rowData.demandCharge != null
          ? rowData.demandCharge.toLocaleString()
          : '',
    },
    {
      header: '공급가액',
      field: 'supval',
      style: { width: '90px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) =>
        rowData.supval != null
          ? rowData.supval.toLocaleString()
          : '',
    },
    {
      header: '부가세',
      field: 'addtax',
      style: { width: '80px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) =>
        rowData.addtax != null
          ? rowData.addtax.toLocaleString()
          : '',
    },
    {
      header: 'Labs의뢰번호',
      field: 'directAcctBar',
      style: { width: '140px' },
      sortable: false,
    },
    {
      header: '랩스매출',
      field: 'labsPrice',
      style: { width: '90px' },
      sortable: false,
      body: (rowData: CustItemSalesResponse) =>
        rowData.labsPrice != null
          ? rowData.labsPrice.toLocaleString()
          : '',
    },
    {
      header: '환자명',
      field: 'patNm',
      style: { width: '80px' },
      sortable: true,
    },
    {
      header: '취소',
      field: 'reqCanYn',
      style: { width: '60px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) =>
        rowData.reqCanYn === true ? 'Y' : 'N',
    },
    {
      header: '사업자등록번호',
      field: 'bizrno',
      style: { width: '120px' },
      sortable: false,
    },
    {
      header: '구분',
      field: 'tstReqDivCd',
      style: { width: '70px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) =>
        getSystemCodeName('RQDV', rowData.tstReqDivCd ?? undefined),
    },
    {
      header: '결과입력일',
      field: 'limsRcvDtime',
      style: { width: '130px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) => fmtDatetime(rowData.limsRcvDtime),
    },
    {
      header: '검사결과',
      field: 'rstShort',
      style: { width: '90px' },
      sortable: true,
    },
    {
      header: '결과예정일',
      field: 'limsTatDt',
      style: { width: '100px' },
      sortable: true,
      body: (rowData: CustItemSalesResponse) => fmtDate(rowData.limsTatDt),
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <div className='flex h-full gap-4 p-4'>
          {/* 좌측 메인 영역 */}
          <div className='flex min-w-0 flex-1 flex-col gap-3'>
            {/* 필터 바 */}
            <div className='flex flex-wrap items-center gap-2'>
              <Dropdown
                value={selectedColumn}
                options={FILTERABLE_COLUMNS}
                onChange={e => handleColumnChange(e.value)}
                optionLabel='header'
                placeholder='컬럼 선택'
                className='w-44'
                filter
              />
              <Dropdown
                value={selectedOperator}
                options={operatorOptions}
                onChange={e => setSelectedOperator(e.value)}
                optionLabel='label'
                optionValue='value'
                placeholder='조건 선택'
                className='w-36'
                disabled={!selectedColumn}
              />
              <InputText
                value={filterValue}
                onChange={e => setFilterValue(e.target.value)}
                placeholder='값 입력'
                className='w-48'
                disabled={!selectedOperator}
                onKeyDown={e => {
                  if (e.key === 'Enter') handleApplyFilter()
                }}
              />
              <button
                className='rounded border border-blue-500 bg-blue-500 px-3 py-1.5 text-sm text-white hover:bg-blue-600 disabled:cursor-not-allowed disabled:opacity-50'
                disabled={
                  !selectedColumn ||
                  !selectedOperator ||
                  filterValue.trim() === ''
                }
                onClick={handleApplyFilter}
                type='button'
              >
                필터 적용
              </button>
            </div>

            {/* 적용된 필터 칩 */}
            {appliedFilters.length > 0 && (
              <div className='flex flex-wrap gap-1.5'>
                {appliedFilters.map((f, i) => (
                  <Chip
                    key={`${f.field}-${f.operator}-${i}`}
                    label={getFilterChipLabel(f)}
                    removable
                    onRemove={() => { handleRemoveFilter(i); return true }}
                    className='text-sm'
                  />
                ))}
              </div>
            )}

            {/* 데이터 테이블 */}
            <div className='flex-1'>
              <ApiDataTable
                api={custItemSalesService.searchCustItemSales}
                columns={dtColumns}
                dataKey='tstItemId'
                emptyMessage={customEmptyMessageThin()}
                isPaginator
                params={searchParam}
                rows={20}
                serverSideSort
                topBtns={[
                  {
                    key: 'excel',
                    txt: '데이터 다운로드',
                    action: handleExcelDownload,
                  },
                ]}
              />
            </div>
          </div>

          {/* 우측 가이드 패널 */}
          <div className='w-56 flex-shrink-0 rounded border border-gray-200 bg-gray-50 p-4 text-sm text-gray-600'>
            <p className='mb-3 font-semibold text-gray-700'>사용 가이드</p>
            <ol className='list-decimal space-y-2 pl-4'>
              <li>
                <strong>컬럼 선택</strong>
                <br />
                조회할 필드를 선택합니다.
              </li>
              <li>
                <strong>조건 선택</strong>
                <br />
                같음 / 다름 / 포함 / 이상 / 이하 중 선택합니다.
              </li>
              <li>
                <strong>값 입력 후 필터 적용</strong>
                <br />
                Enter 또는 버튼으로 필터를 추가합니다.
              </li>
              <li>
                <strong>필터 제거</strong>
                <br />
                적용된 필터 칩의 X를 클릭해 제거합니다.
              </li>
              <li>
                <strong>데이터 다운로드</strong>
                <br />
                현재 필터 조건 전체를 엑셀로 내려받습니다.
              </li>
            </ol>
            <p className='mt-4 text-xs text-gray-400'>
              * 서비스 외부 필드(거래처명·담당자명 등)는 정렬이 지원되지 않습니다.
            </p>
          </div>
        </div>
      </PageContent>
    </>
  )
}

export default Page
