// ID - LABS_CLOSING_CMPARSN
import {
  LabsClosingDetailResponse,
  LabsClosingSearchParam,
  LabsClosingSummaryResponse,
  SyncProgressEvent,
  labsClosingService,
} from '@/core/services/bill/labsClosing.service'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import { Column } from 'primereact/column'
import { ColumnProps } from 'primereact/column'
import { ColumnGroup } from 'primereact/columngroup'
import { ProgressBar } from 'primereact/progressbar'
import { Row } from 'primereact/row'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '마감정산비교[Labs]'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const { openAlert } = useDialog(DialogType.CustomDlg)

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const defaultStartDt = dayjs().startOf('month').format('YYYY-MM-DD')
  const defaultEndDt = dayjs().endOf('month').format('YYYY-MM-DD')

  const FIXED_CUST_CD = 'G010000'
  const FIXED_CUST_NM = 'G010000 - Gclabs'

  const [searchValues, setSearchValues] = useState({
    startDt: defaultStartDt,
    endDt: defaultEndDt,
    custCd: FIXED_CUST_CD,
  })
  const [selectedSummaryRow, setSelectedSummaryRow] =
    useState<LabsClosingSummaryResponse | null>(null)
  const [summaryParams, setSummaryParams] =
    useState<LabsClosingSearchParam | null>(null)
  const [detailParams, setDetailParams] =
    useState<LabsClosingSearchParam | null>(null)
  const [isSyncing, setIsSyncing] = useState(false)
  const [syncProgress, setSyncProgress] = useState({ current: 0, total: 0 })
  const [summaryData, setSummaryData] = useState<LabsClosingSummaryResponse[]>(
    []
  )

  // 상세목록 인라인 필터 상태
  const [detailFilter, setDetailFilter] = useState({
    startTstReqNo: '',
    endTstReqNo: '',
    labsCanYn: false,
    genomeCanYn: false,
  })

  const buildSearchParam = (): LabsClosingSearchParam => ({
    startDt: searchValues.startDt,
    endDt: searchValues.endDt,
    custCd: searchValues.custCd || undefined,
  })

  const buildDetailParam = (
    baseParam: LabsClosingSearchParam,
    tstReqDt: string
  ): LabsClosingSearchParam => ({
    ...baseParam,
    tstReqDt: dayjs(tstReqDt, 'YYYYMMDD').format('YYYY-MM-DD'),
    startTstReqNo: detailFilter.startTstReqNo
      ? Number(detailFilter.startTstReqNo)
      : undefined,
    endTstReqNo: detailFilter.endTstReqNo
      ? Number(detailFilter.endTstReqNo)
      : undefined,
    labsCanYn: detailFilter.labsCanYn ? true : undefined,
    genomeCanYn: detailFilter.genomeCanYn ? true : undefined,
  })

  const handleSearch = async () => {
    const params = buildSearchParam()
    setSummaryParams(params)
    setDetailParams(null)
    setSelectedSummaryRow(null)
  }

  const handleReset = () => {
    setSearchValues({
      startDt: defaultStartDt,
      endDt: defaultEndDt,
      custCd: FIXED_CUST_CD,
    })
    setSummaryParams(null)
    setDetailParams(null)
    setSelectedSummaryRow(null)
    setDetailFilter({
      startTstReqNo: '',
      endTstReqNo: '',
      labsCanYn: false,
      genomeCanYn: false,
    })
  }

  const handleSummaryRowClick = (row: LabsClosingSummaryResponse) => {
    setSelectedSummaryRow(row)
    setDetailParams(buildDetailParam(buildSearchParam(), row.tstReqDt))
  }

  const handleApplyDetailFilter = () => {
    if (!selectedSummaryRow) return
    setDetailParams(
      buildDetailParam(buildSearchParam(), selectedSummaryRow.tstReqDt)
    )
  }

  const handleLabsSync = async () => {
    if (isSyncing) return

    const start = dayjs(searchValues.startDt)
    const end = dayjs(searchValues.endDt)
    if (end.diff(start, 'day') > 31) {
      openAlert('알림', '조회 기간은 최대 31일까지 가능합니다.')
      return
    }

    setIsSyncing(true)
    setSyncProgress({ current: 0, total: 0 })
    let finalSyncCount = 0

    try {
      await labsClosingService.syncLabsStream(
        buildSearchParam(),
        (event: SyncProgressEvent) => {
          setSyncProgress({ current: event.current, total: event.total })
          if (event.done && event.syncCount != null) {
            finalSyncCount = event.syncCount
          }
        }
      )
      openAlert('동기화 완료', `Labs 동기화 완료: ${finalSyncCount}건 업데이트`)
      handleSearch()
    } catch (e) {
      console.error('Labs 동기화 실패', e)
      openAlert('오류', 'Labs 동기화 중 오류가 발생했습니다.')
    } finally {
      setIsSyncing(false)
      setSyncProgress({ current: 0, total: 0 })
    }
  }

  const handleSummaryExcel = useCallback(async () => {
    if (!summaryParams) return
    const response = await labsClosingService.summaryExcel(summaryParams)
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `Labs마감정산_요약_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [summaryParams])

  const handleDetailExcel = useCallback(async () => {
    if (!detailParams) return
    const response = await labsClosingService.detailExcel(detailParams)
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `Labs마감정산_상세_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [detailParams])

  const fmtTstReqDt = (dt: string) => {
    if (!dt || dt.length !== 8) return dt
    return `${dt.slice(0, 4)}-${dt.slice(4, 6)}-${dt.slice(6, 8)}`
  }

  const fmtReqNo = (no: string) => {
    if (!no || no.length <= 8) return no
    const datePart = no.slice(0, 8)
    const rest = no.slice(8)
    if (rest.length > 4) {
      return `${datePart}-${rest.slice(0, rest.length - 4)}-${rest.slice(-4)}`
    }
    return `${datePart}-${rest}`
  }

  // 월별목록 총계
  const summaryTotals = useMemo(
    () => ({
      labsReqAmt: summaryData.reduce((s, r) => s + (r.labsReqAmt ?? 0), 0),
      genomeAmt: summaryData.reduce((s, r) => s + (r.genomeAmt ?? 0), 0),
      difExceptCancel: summaryData.reduce(
        (s, r) => s + (r.difExceptCancel ?? 0),
        0
      ),
      difIncludeCancel: summaryData.reduce(
        (s, r) => s + (r.difIncludeCancel ?? 0),
        0
      ),
    }),
    [summaryData]
  )

  const summaryFooterGroup = (
    <ColumnGroup>
      <Row>
        <Column
          footer='합계'
          footerStyle={{ textAlign: 'center', fontWeight: 'bold' }}
        />
        <Column
          footer={summaryTotals.labsReqAmt.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column
          footer={summaryTotals.genomeAmt.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column
          footer={summaryTotals.difExceptCancel.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column
          footer={summaryTotals.difIncludeCancel.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
      </Row>
    </ColumnGroup>
  )

  const summaryColumns: ColumnProps[] = [
    {
      header: '재단의뢰일',
      field: 'tstReqDt',
      style: { minWidth: '110px' },
      sortable: true,
      body: (row: LabsClosingSummaryResponse) => fmtTstReqDt(row.tstReqDt),
    },
    {
      header: '외주의뢰금액',
      field: 'labsReqAmt',
      bodyStyle: { textAlign: 'right' },
      style: { minWidth: '120px' },
      sortable: true,
      body: (row: LabsClosingSummaryResponse) =>
        row.labsReqAmt?.toLocaleString(),
    },
    {
      header: 'GENOME금액',
      field: 'genomeAmt',
      bodyStyle: { textAlign: 'right' },
      style: { minWidth: '120px' },
      sortable: true,
      body: (row: LabsClosingSummaryResponse) =>
        row.genomeAmt?.toLocaleString(),
    },
    {
      header: '차액(취소제외)',
      field: 'difExceptCancel',
      bodyStyle: { textAlign: 'right' },
      style: { minWidth: '120px' },
      sortable: true,
      body: (row: LabsClosingSummaryResponse) =>
        row.difExceptCancel?.toLocaleString(),
    },
    {
      header: '차액(취소포함)',
      field: 'difIncludeCancel',
      bodyStyle: { textAlign: 'right' },
      style: { minWidth: '120px' },
      sortable: true,
      body: (row: LabsClosingSummaryResponse) =>
        row.difIncludeCancel?.toLocaleString(),
    },
  ]

  const detailColumns: ColumnProps[] = [
    {
      header: '의뢰번호',
      field: 'labsReqNo',
      style: { minWidth: '180px' },
      sortable: true,
      body: (row: LabsClosingDetailResponse) => fmtReqNo(row.labsReqNo),
    },
    {
      header: '종목',
      field: 'labsTstCd',
      style: { minWidth: '70px' },
      sortable: true,
    },
    {
      header: '금액',
      field: 'labsAmt',
      bodyStyle: { textAlign: 'right' },
      style: { minWidth: '90px' },
      sortable: true,
      body: (row: LabsClosingDetailResponse) => row.labsAmt?.toLocaleString(),
    },
    {
      header: '취소',
      field: 'labsCanYn',
      style: { minWidth: '60px' },
      bodyStyle: { textAlign: 'center' },
      sortable: true,
    },
    {
      header: '지놈의뢰번호',
      field: 'genomeCustTstReqNo',
      style: { minWidth: '180px' },
      sortable: true,
    },
    {
      header: '지놈종목',
      field: 'genomeTstCd',
      style: { minWidth: '80px' },
      sortable: true,
    },
    {
      header: '지놈금액',
      field: 'genomeAmt',
      bodyStyle: { textAlign: 'right' },
      style: { minWidth: '90px' },
      sortable: true,
      body: (row: LabsClosingDetailResponse) => row.genomeAmt?.toLocaleString(),
    },
    {
      header: '지놈취소',
      field: 'genomeCanYn',
      style: { minWidth: '70px' },
      bodyStyle: { textAlign: 'center' },
      sortable: true,
    },
    {
      header: '차이',
      field: 'diffAmt',
      bodyStyle: { textAlign: 'right' },
      style: { minWidth: '80px' },
      sortable: true,
      body: (row: LabsClosingDetailResponse) => row.diffAmt?.toLocaleString(),
    },
    {
      header: '취소사유',
      field: 'cancelReason',
      style: { minWidth: '120px' },
      sortable: true,
    },
  ]

  return (
    <>
      {isSyncing && (
        <div className='fixed inset-0 z-[999] flex items-center justify-center bg-black/40'>
          <div className='flex w-[520px] flex-col gap-4 rounded-xl bg-white p-8 shadow-xl'>
            <p className='text-center text-sm leading-relaxed text-gray-700'>
              해당 작업은 의료재단과 대용량 데이터를 통신하는 작업으로 많은
              시간이 소요됩니다.
            </p>
            {syncProgress.total > 0 ? (
              <>
                <ProgressBar
                  value={Math.round(
                    (syncProgress.current / syncProgress.total) * 100
                  )}
                />
                <p className='text-center text-xs text-gray-500'>
                  {syncProgress.current} / {syncProgress.total}건
                </p>
              </>
            ) : (
              <ProgressBar mode='indeterminate' />
            )}
          </div>
        </div>
      )}
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='의뢰일자'>
                <FormDate
                  name='startDt'
                  value={dayjs(searchValues.startDt).toDate()}
                  onChange={res =>
                    setSearchValues(prev => ({
                      ...prev,
                      startDt: res.value
                        ? dayjs(res.value as Date).format('YYYY-MM-DD')
                        : prev.startDt,
                    }))
                  }
                />
                ~
                <FormDate
                  name='endDt'
                  value={dayjs(searchValues.endDt).toDate()}
                  onChange={res =>
                    setSearchValues(prev => ({
                      ...prev,
                      endDt: res.value
                        ? dayjs(res.value as Date).format('YYYY-MM-DD')
                        : prev.endDt,
                    }))
                  }
                />
              </FormField>
              <FormField label='고객코드'>
                <FormInput
                  name='custCd'
                  value={FIXED_CUST_NM}
                  onChange={() => {}}
                  disabled
                />
              </FormField>
            </FormRow>
          </Form>

          <div className='flex items-center justify-center gap-2'>
            <SearchFormBtns
              initialize={handleReset}
              submitForm={handleSearch}
            />
            <Button
              disabled={isSyncing}
              outlined
              severity='secondary'
              size='large'
              onClick={handleLabsSync}
            >
              {isSyncing ? '동기화 중...' : 'Labs 동기화'}
            </Button>
          </div>
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* 좌우 Split: 좌측 월별요약 / 우측 상세목록 */}
          <div className='grid grid-cols-[38%_1fr] gap-6'>
            {/* 좌측: 월별 요약 */}
            <TwGridBox>
              <ApiDataTable
                api={labsClosingService.getSummary}
                params={summaryParams}
                allowApiCall={summaryParams != null}
                columns={summaryColumns}
                dataKey='tstReqDt'
                footerColumnGroup={
                  summaryData.length > 0 ? summaryFooterGroup : undefined
                }
                isHideTotal
                isPaginator
                onRowClick={e => handleSummaryRowClick(e.data)}
                onValueChange={data => setSummaryData(data)}
                scrollHeight='500px'
                selectedRowClassName='bg-green-100'
                selectedRowKey={selectedSummaryRow?.tstReqDt}
                selectionMode='single'
                title='월별목록'
                topBtns={[
                  {
                    key: 'excel',
                    txt: '엑셀',
                    action: handleSummaryExcel,
                  },
                ]}
              />
            </TwGridBox>

            {/* 우측: 상세 목록 */}
            <TwGridBox>
              {/* 인라인 필터 */}
              <div className='mb-2 flex flex-wrap items-center gap-3 text-sm'>
                <span className='text-gray-600'>의뢰번호</span>
                <input
                  className='w-24 rounded border border-gray-300 px-2 py-1.5 text-sm'
                  min={0}
                  placeholder='시작'
                  type='number'
                  value={detailFilter.startTstReqNo}
                  onChange={e =>
                    setDetailFilter(prev => ({
                      ...prev,
                      startTstReqNo: e.target.value,
                    }))
                  }
                />
                <span>~</span>
                <input
                  className='w-24 rounded border border-gray-300 px-2 py-1.5 text-sm'
                  min={0}
                  placeholder='종료'
                  type='number'
                  value={detailFilter.endTstReqNo}
                  onChange={e =>
                    setDetailFilter(prev => ({
                      ...prev,
                      endTstReqNo: e.target.value,
                    }))
                  }
                />
                <span className='ml-2 border-l border-gray-300 pl-3' />
                <label className='flex cursor-pointer items-center gap-1'>
                  <Checkbox
                    checked={detailFilter.labsCanYn}
                    onChange={e =>
                      setDetailFilter(prev => ({
                        ...prev,
                        labsCanYn: e.checked ?? false,
                      }))
                    }
                  />
                  <span>Labs취소만</span>
                </label>
                <label className='flex cursor-pointer items-center gap-1'>
                  <Checkbox
                    checked={detailFilter.genomeCanYn}
                    onChange={e =>
                      setDetailFilter(prev => ({
                        ...prev,
                        genomeCanYn: e.checked ?? false,
                      }))
                    }
                  />
                  <span>지놈취소만</span>
                </label>
                <Button
                  disabled={!selectedSummaryRow}
                  outlined
                  severity='secondary'
                  size='small'
                  onClick={handleApplyDetailFilter}
                >
                  적용
                </Button>
              </div>
              <ApiDataTable
                api={labsClosingService.getDetail}
                params={detailParams}
                allowApiCall={detailParams != null}
                columns={detailColumns}
                dataKey='reqStgId'
                isHideTotal
                isPaginator
                scrollHeight='500px'
                serverSideSort
                title='상세목록'
                topBtns={[
                  {
                    key: 'excel',
                    txt: '엑셀',
                    action: handleDetailExcel,
                  },
                ]}
              />
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
