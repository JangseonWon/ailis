// ID - AGING_ANALYSIS
import {
  AgingAnalysisResponse,
  AgingAnalysisSearchParam,
} from '@/core/dto/bill/agingAnalysis.dto'
import { agingAnalysisService } from '@/core/services/bill/agingAnalysis.service'
import customerService from '@/core/services/customer/customer.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormCheckboxGroups,
  FormDate,
  FormField,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import useApi from '@hooks/shared/api/useApi'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '채권연령 분석'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  // 검색 조건
  const [startMonth, setStartMonth] = useState<Date>(
    dayjs().subtract(11, 'month').startOf('month').toDate()
  )
  const [endMonth, setEndMonth] = useState<Date>(
    dayjs().startOf('month').toDate()
  )
  const [custCd, setCustCd] = useState<string>('')
  const [custDisplay, setCustDisplay] = useState<string>('')
  const [excludeZero, setExcludeZero] = useState<string[]>([])

  // 조회 결과
  const [data, setData] = useState<any[]>([])
  const [searchedParams, setSearchedParams] =
    useState<AgingAnalysisSearchParam | null>(null)

  const flattenData = useCallback(
    (rows: AgingAnalysisResponse[]): any[] =>
      rows.map(row => {
        const flat: any = { ...row }
        if (row.monthlyDemands) {
          Object.entries(row.monthlyDemands).forEach(([month, val]) => {
            flat[`month_${month}`] = val
          })
        }
        return flat
      }),
    []
  )

  const { callApi: fetchData } = useApi({
    api: agingAnalysisService.getAgingAnalysis,
    onSuccess: (res: AgingAnalysisResponse[]) => setData(flattenData(res)),
  })

  const buildSearchParam = useCallback((): AgingAnalysisSearchParam => {
    return {
      startMonth: dayjs(startMonth).format('YYYY-MM'),
      endMonth: dayjs(endMonth).format('YYYY-MM'),
      custCd: custCd || undefined,
      excludeZeroBalance: excludeZero.includes('1'),
    }
  }, [startMonth, endMonth, custCd, excludeZero])

  const submitSearchForm = useCallback(async () => {
    const params = buildSearchParam()
    setSearchedParams(params)
    await fetchData(params)
  }, [buildSearchParam, fetchData])

  const handleReset = useCallback(() => {
    setStartMonth(dayjs().subtract(11, 'month').startOf('month').toDate())
    setEndMonth(dayjs().startOf('month').toDate())
    setCustCd('')
    setCustDisplay('')
    setExcludeZero([])
    setData([])
    setSearchedParams(null)
  }, [])

  const handleExcelDownload = useCallback(async () => {
    const params = searchedParams ?? buildSearchParam()
    const res = await agingAnalysisService.downloadExcel(params)
    const url = window.URL.createObjectURL(res.data)
    const link = document.createElement('a')
    link.href = url
    link.download = `채권연령분석_${dayjs().format('YYYY-MM-DD')}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
  }, [searchedParams, buildSearchParam])

  // 동적 월 컬럼 생성
  const monthColumns = useMemo((): string[] => {
    if (!searchedParams) return []
    const months: string[] = []
    let current = dayjs(searchedParams.startMonth + '-01')
    const end = dayjs(searchedParams.endMonth + '-01')
    while (!current.isAfter(end)) {
      months.push(current.format('YYYY-MM'))
      current = current.add(1, 'month')
    }
    return months
  }, [searchedParams])

  const dtColumns: ColumnProps[] = useMemo(() => {
    const cols: ColumnProps[] = [
      {
        header: '고객코드',
        field: 'rprsCustCd',
        style: { width: '100px' },
        sortable: true,
      },
      {
        header: '고객명',
        field: 'rprsCustNm',
        style: { width: '150px' },
        sortable: true,
      },
      ...monthColumns.map(m => ({
        header: m,
        field: `month_${m}`,
        style: { width: '110px', textAlign: 'right' as const },
        sortable: true,
        body: (rowData: any) => (rowData[`month_${m}`] ?? 0).toLocaleString(),
      })),
      {
        header: (
          <div>
            기간내
            <br />
            평균매출액
          </div>
        ),
        field: 'avgDemandCharge',
        style: { width: '120px', textAlign: 'right' as const },
        headerStyle: { paddingTop: '0', paddingBottom: '0' },
        sortable: true,
        body: (rowData: any) =>
          rowData.avgDemandCharge?.toLocaleString() ?? '0',
      },
      {
        header: (
          <div>
            기간내
            <br />
            평균수금액
          </div>
        ),
        field: 'avgCollectAmt',
        style: { width: '120px', textAlign: 'right' as const },
        headerStyle: { paddingTop: '0', paddingBottom: '0' },
        sortable: true,
        body: (rowData: any) => rowData.avgCollectAmt?.toLocaleString() ?? '0',
      },
      {
        header: (
          <div>
            현재
            <br />
            미수금
          </div>
        ),
        field: 'currentBalance',
        style: { width: '120px', textAlign: 'right' as const },
        headerStyle: { paddingTop: '0', paddingBottom: '0' },
        sortable: true,
        body: (rowData: any) => rowData.currentBalance?.toLocaleString() ?? '0',
      },
    ]
    return cols
  }, [monthColumns])

  const handleCustAutoComplete = useCallback((e: any) => {
    if (e.value && typeof e.value === 'object') {
      setCustCd(e.value.custCd)
      setCustDisplay(`${e.value.custCd} - ${e.value.custNm}`)
    } else {
      setCustCd('')
      setCustDisplay(e.value ?? '')
    }
  }, [])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='quarter'>
              <FormField label='시작월'>
                <FormDate
                  dateFormat='yy-mm'
                  value={startMonth}
                  view='month'
                  onChange={e => e.value && setStartMonth(e.value as Date)}
                />
              </FormField>
              <FormField label='종료월'>
                <FormDate
                  dateFormat='yy-mm'
                  value={endMonth}
                  view='month'
                  onChange={e => e.value && setEndMonth(e.value as Date)}
                />
              </FormField>
              <FormField label='대표거래처'>
                <FormAutoInput
                  value={custDisplay}
                  onChange={handleCustAutoComplete}
                  apiService={customerService.getRprsCustCdNmAutoCompleteList}
                  searchParamKey='custCdNm'
                  displayField='custNm'
                  itemTemplate={(item: any) =>
                    `${item.custCd} - ${item.custNm}`
                  }
                />
              </FormField>
              <FormField label=''>
                <FormCheckboxGroups
                  inputData={[{ val: '1', txt: '미수금 0원 제외' }]}
                  value={excludeZero}
                  onChange={e => setExcludeZero(e.value ?? [])}
                />
              </FormField>
            </FormRow>
          </Form>
          <SearchFormBtns
            initialize={handleReset}
            submitForm={submitSearchForm}
          />
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <ApiDataTable
            apiData={data}
            columns={dtColumns}
            dataKey='rprsCustCd'
            title='채권연령 분석'
            topBtns={[
              {
                key: 'excel',
                txt: '엑셀',
                action: handleExcelDownload,
              },
            ]}
            isHideTotal={false}
            scrollHeight='65vh'
            virtualScrollerOptions={{ itemSize: 46 }}
          />
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
