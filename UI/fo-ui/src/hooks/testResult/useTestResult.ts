import dayjs from 'dayjs'
import JSZip from 'jszip'
import { useCallback, useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'
import type {
  TstResultCsvResponse,
  TstResultDetailResponse,
  TstResultListResponse,
  TstResultMasterResponse,
  TstResultSearchParam,
  TstResultSubRstResponse,
  TstResultTstItemOption,
} from '@/core/dto/testResult.dto'
import testResultService from '@/core/services/testResult.service'
import { useApi } from '@/hooks/shared/api/useApi'
import useDialog from '@/hooks/shared/useDialog'
import { DialogType } from '@/core/enums/common.enums'
import attachmentService from '@/core/services/attachment.service'

const DEFAULT_FILE_NM_PATTERN = '{tstReqDtFormatted}_{reqNo}.{ext}'
const DEFAULT_SINGLE_ZIP_PATTERN = '{hospChartNo}_{tstReqDtFormatted}_{tstCd}'
const DEFAULT_BATCH_ZIP_PATTERN = '{startDt}_{endDt}'

const resolveFileName = (
  pattern: string,
  vars: {
    hospChartNo: string
    tstReqDtFormatted: string
    tstCd: string
    seq: string
    reqNo: string
    ext: string
  },
): string =>
  pattern
    .replace('{hospChartNo}', vars.hospChartNo)
    .replace('{tstReqDtFormatted}', vars.tstReqDtFormatted)
    .replace('{tstCd}', vars.tstCd)
    .replace('{seq}', vars.seq)
    .replace('{reqNo}', vars.reqNo)
    .replace('{ext}', vars.ext)

const resolveSingleZipName = (
  pattern: string,
  vars: { hospChartNo: string; tstReqDtFormatted: string; tstCd: string; reqNo: string },
): string =>
  pattern
    .replace('{hospChartNo}', vars.hospChartNo)
    .replace('{tstReqDtFormatted}', vars.tstReqDtFormatted)
    .replace('{tstCd}', vars.tstCd)
    .replace('{reqNo}', vars.reqNo)

const resolveBatchZipName = (
  pattern: string,
  vars: { startDt: string; endDt: string; count: string },
): string =>
  pattern
    .replace('{startDt}', vars.startDt)
    .replace('{endDt}', vars.endDt)
    .replace('{count}', vars.count)

type FormValues = {
  tstReqNo: string
  startDt: string
  endDt: string
  dateType: 'REQUEST' | 'RESULT'
  tstCd: string
  patNm: string
  hospChartNo: string
  patBday: string
  drNm: string
  insuCd: string
  mediSbjtNm: string
}

const getInitialValues = (): FormValues => ({
  tstReqNo: '',
  startDt: dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  endDt: dayjs().format('YYYY-MM-DD'),
  dateType: 'REQUEST',
  tstCd: '',
  patNm: '',
  hospChartNo: '',
  patBday: '',
  drNm: '',
  insuCd: '',
  mediSbjtNm: '',
})

const buildFetchParams = (
  params: FormValues,
  p: number,
  dir: 'asc' | 'desc',
  size: number,
  field?: string,
): TstResultSearchParam => ({
  tstReqNo: params.tstReqNo ? Number(params.tstReqNo) : undefined,
  startDt: params.startDt || undefined,
  endDt: params.endDt || undefined,
  dateType: params.dateType,
  tstCd: params.tstCd || undefined,
  patNm: params.patNm || undefined,
  hospChartNo: params.hospChartNo || undefined,
  patBday: params.patBday || undefined,
  drNm: params.drNm || undefined,
  insuCd: params.insuCd || undefined,
  mediSbjtNm: params.mediSbjtNm || undefined,
  sortField: field || undefined,
  sortDir: dir,
  page: p,
  size,
})

const useTestResult = () => {
  const { t } = useTranslation('page/TestResult')
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const [values, setValues] = useState<FormValues>(getInitialValues())
  const [dataList, setDataList] = useState<TstResultListResponse[]>([])
  const [totalElements, setTotalElements] = useState(0)
  const [page, setPage] = useState(0)
  const [selectedRow, setSelectedRow] = useState<TstResultListResponse | null>(null)
  const [checkedRows, setCheckedRows] = useState<TstResultListResponse[]>([])
  const [detail, setDetail] = useState<TstResultDetailResponse | null>(null)
  const [masterItems, setMasterItems] = useState<TstResultMasterResponse[]>([])
  const [selectedMasterRow, setSelectedMasterRow] = useState<TstResultMasterResponse | null>(null)
  const [subResults, setSubResults] = useState<TstResultSubRstResponse[]>([])
  const [tstItemOptions, setTstItemOptions] = useState<TstResultTstItemOption[]>([])
  const [fileNmPattern, setFileNmPattern] = useState<string>(DEFAULT_FILE_NM_PATTERN)
  const [singleZipPattern, setSingleZipPattern] = useState<string>(DEFAULT_SINGLE_ZIP_PATTERN)
  const [batchZipPattern, setBatchZipPattern] = useState<string>(DEFAULT_BATCH_ZIP_PATTERN)
  const [isFilterOpen, setIsFilterOpen] = useState(false)
  const [pageSize, setPageSize] = useState(15)
  const [sortField, setSortField] = useState<string | undefined>(undefined)
  const [sortDir, setSortDir] = useState<'asc' | 'desc'>('desc')

  const { callApi: fetchList } = useApi<
    TstResultSearchParam,
    { content: TstResultListResponse[]; totalElements: number }
  >({
    api: (params) => testResultService.getResultPage(params),
    onSuccess: (data) => {
      setDataList(data?.content ?? [])
      setTotalElements(data?.totalElements ?? 0)
    },
  })

  const search = useCallback(
    (
      params: FormValues,
      p = 0,
      sizeOverride?: number,
      dirOverride?: 'asc' | 'desc',
      fieldOverride?: string,
    ) => {
      fetchList(
        buildFetchParams(
          params,
          p,
          dirOverride ?? sortDir,
          sizeOverride ?? pageSize,
          fieldOverride ?? sortField,
        ),
      )
    },
    [sortDir, sortField, pageSize],
  )

  // 최초 1회 로드
  useEffect(() => {
    fetchList(buildFetchParams(getInitialValues(), 0, 'desc', 15))
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    testResultService
      .getFileNmPattern()
      .then((res) => {
        setFileNmPattern(res.data.pattern)
        setSingleZipPattern(res.data.singleZipPattern)
        setBatchZipPattern(res.data.batchZipPattern)
      })
      .catch(() => {
        setFileNmPattern(DEFAULT_FILE_NM_PATTERN)
        setSingleZipPattern(DEFAULT_SINGLE_ZIP_PATTERN)
        setBatchZipPattern(DEFAULT_BATCH_ZIP_PATTERN)
      })
  }, [])

  useEffect(() => {
    testResultService
      .getTstItemOptions({
        startDt: values.startDt || undefined,
        endDt: values.endDt || undefined,
        dateType: values.dateType,
      })
      .then((res) => setTstItemOptions(res.data))
      .catch(() => setTstItemOptions([]))
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [values.startDt, values.endDt, values.dateType])

  useEffect(() => {
    if (!selectedMasterRow || !selectedRow) {
      setSubResults([])
      return
    }
    testResultService
      .getSubResults(selectedRow.tstReqDt, selectedRow.tstReqNo, selectedMasterRow.tstCd)
      .then((res) => setSubResults(res.data))
      .catch(() => setSubResults([]))
  }, [selectedMasterRow, selectedRow])

  const handleSubmit = useCallback(() => {
    setPage(0)
    setSelectedRow(null)
    setCheckedRows([])
    setDetail(null)
    setMasterItems([])
    setSelectedMasterRow(null)
    setSubResults([])
    search(values, 0)
  }, [search, values])

  const handleReset = useCallback(() => {
    const initial = getInitialValues()
    setValues(initial)
    setPage(0)
    setSortField(undefined)
    setSortDir('desc')
    setSelectedRow(null)
    setCheckedRows([])
    setDetail(null)
    setMasterItems([])
    setSelectedMasterRow(null)
    setSubResults([])
    search(initial, 0, pageSize, 'desc', undefined)
  }, [search, pageSize])

  const handlePageChange = useCallback(
    (e: { page?: number }) => {
      const nextPage = e.page ?? 0
      setPage(nextPage)
      search(values, nextPage)
    },
    [search, values],
  )

  const handleSort = useCallback(
    (e: { sortField: string; sortOrder: number | null | undefined }) => {
      const dir: 'asc' | 'desc' = e.sortOrder === 1 ? 'asc' : 'desc'
      setSortField(e.sortField)
      setSortDir(dir)
      setPage(0)
      setSelectedRow(null)
      setCheckedRows([])
      fetchList(buildFetchParams(values, 0, dir, pageSize, e.sortField))
    },
    [values, pageSize],
  )

  const handlePageSizeChange = useCallback(
    (newSize: number) => {
      setPageSize(newSize)
      setPage(0)
      fetchList(buildFetchParams(values, 0, sortDir, newSize, sortField))
    },
    [values, sortDir, sortField],
  )

  const handleQuickDate = useCallback(
    (unit: 'today' | '3days' | '1week' | '1month' | '3months') => {
      const end = dayjs().format('YYYY-MM-DD')
      let start = end
      if (unit === '3days') start = dayjs().subtract(3, 'day').format('YYYY-MM-DD')
      else if (unit === '1week') start = dayjs().subtract(7, 'day').format('YYYY-MM-DD')
      else if (unit === '1month') start = dayjs().subtract(1, 'month').format('YYYY-MM-DD')
      else if (unit === '3months') start = dayjs().subtract(3, 'month').format('YYYY-MM-DD')
      setValues((prev) => ({ ...prev, startDt: start, endDt: end }))
    },
    [],
  )

  const toggleFilter = useCallback(() => setIsFilterOpen((prev) => !prev), [])

  const handleChange = (e: any) => {
    const name: string = e.target?.name ?? e.name
    const value = e.target?.value ?? e.value
    if (value instanceof Date) {
      setValues((prev) => ({ ...prev, [name]: dayjs(value).format('YYYY-MM-DD') }))
    } else {
      setValues((prev) => ({ ...prev, [name]: value ?? '' }))
    }
  }

  const handleRowSelect = useCallback(async (row: TstResultListResponse) => {
    setSelectedRow(row)
    setSelectedMasterRow(null)
    setSubResults([])
    const [detailRes, masterRes] = await Promise.all([
      testResultService.getDetail(row.tstReqDt, row.tstReqNo),
      testResultService.getMasterItems(row.tstReqDt, row.tstReqNo),
    ])
    setDetail(detailRes.data)
    setMasterItems(masterRes.data)
  }, [])

  const handleBatchDownload = useCallback(async () => {
    if (checkedRows.length === 0) return

    try {
      const outerZip = new JSZip()

      for (const row of checkedRows) {
        const masterRes = await testResultService.getMasterItems(row.tstReqDt, row.tstReqNo)
        const items = masterRes.data

        for (const item of items) {
          if (!item.atchGrupId) continue

          const hospChartNo = row.hospChartNo ?? 'unknown'
          const tstReqDtFormatted = (row.tstReqDt ?? '').replace(/-/g, '')
          const tstCd = item.custTstCd ?? item.tstCd
          const reqNo = String(row.tstReqNo ?? '')

          const filesRes = await attachmentService.getByGroupId(item.atchGrupId)
          const files = filesRes.data

          const innerZip = new JSZip()
          for (const [idx, file] of files.entries()) {
            if (!file.attachedFileId) continue
            const fileRes = await attachmentService.downloadFile(file.attachedFileId)
            const ext = file.fileExtension ? file.fileExtension.replace(/^\./, '') : ''
            const seq = String(idx + 1).padStart(2, '0')
            const innerName = resolveFileName(fileNmPattern, {
              hospChartNo,
              tstReqDtFormatted,
              tstCd,
              seq,
              reqNo,
              ext,
            })
            innerZip.file(innerName, fileRes.data)
          }

          const innerContent = await innerZip.generateAsync({ type: 'blob' })
          const innerZipName = resolveSingleZipName(singleZipPattern, {
            hospChartNo,
            tstReqDtFormatted,
            tstCd,
            reqNo,
          })
          outerZip.file(`${innerZipName}.zip`, innerContent)
        }
      }

      const startStr = (values.startDt ?? '').replace(/-/g, '')
      const endStr = (values.endDt ?? '').replace(/-/g, '')
      const outerZipName = resolveBatchZipName(batchZipPattern, {
        startDt: startStr,
        endDt: endStr,
        count: String(checkedRows.length),
      })
      const outerContent = await outerZip.generateAsync({ type: 'blob' })
      const url = URL.createObjectURL(outerContent)
      const a = document.createElement('a')
      a.href = url
      a.download = `${outerZipName}.zip`
      a.click()
      URL.revokeObjectURL(url)
    } catch {
      openAlert(t('detail.title'), t('msg.downloadFail'))
    }
  }, [batchZipPattern, checkedRows, fileNmPattern, openAlert, singleZipPattern, t, values])

  const handleCsvDownload = useCallback(async () => {
    const res = await testResultService.getCsvData({
      tstReqNo: values.tstReqNo ? Number(values.tstReqNo) : undefined,
      startDt: values.startDt || undefined,
      endDt: values.endDt || undefined,
      dateType: values.dateType,
    })
    const data: TstResultCsvResponse[] = res.data
    if (!data.length) return

    const headers = [
      t('csv.headerReqDate'),
      t('csv.headerHospRegNo'),
      t('csv.headerSpecimenNo'),
      t('csv.headerPatNm'),
      t('csv.headerTstCd'),
      t('csv.headerTstNm'),
      t('csv.headerSeqDiv'),
      t('csv.headerTstRst'),
    ]
    const rows = data.map((r) => [
      r.tstReqDt.replace(/-/g, ''),
      r.hospChartNo ?? '',
      r.memo ?? '',
      r.patNm ?? '',
      r.tstCd,
      r.tstNm,
      '',
      r.tstRst ?? '',
    ])
    const csvContent = [headers, ...rows]
      .map((row) => row.map((cell) => `"${String(cell).replace(/"/g, '""')}"`).join(','))
      .join('\n')

    const BOM = '\uFEFF'
    const blob = new Blob([BOM + csvContent], { type: 'text/csv;charset=utf-8;' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url

    const startStr = (values.startDt ?? '').replace(/-/g, '')
    const endStr = (values.endDt ?? '').replace(/-/g, '')
    const firstCd = data[0]?.tstFileCd
    const fileName = firstCd
      ? t('csv.fileNameWithCode', { code: firstCd, start: startStr, end: endStr })
      : t('csv.fileName', { start: startStr, end: endStr })
    a.download = fileName
    a.click()
    URL.revokeObjectURL(url)
  }, [values])

  const handleDownload = useCallback(
    async (atchGrupId: string, tstCd: string) => {
      try {
        const hospChartNo = selectedRow?.hospChartNo ?? 'unknown'
        const tstReqDtFormatted = (selectedRow?.tstReqDt ?? '').replace(/-/g, '')
        const reqNo = String(selectedRow?.tstReqNo ?? '')

        const filesRes = await attachmentService.getByGroupId(atchGrupId)
        const files = filesRes.data

        const zip = new JSZip()
        for (const [idx, file] of files.entries()) {
          if (!file.attachedFileId) continue
          const fileRes = await attachmentService.downloadFile(file.attachedFileId)
          const ext = file.fileExtension ? file.fileExtension.replace(/^\./, '') : ''
          const seq = String(idx + 1).padStart(2, '0')
          const innerName = resolveFileName(fileNmPattern, {
            hospChartNo,
            tstReqDtFormatted,
            tstCd,
            seq,
            reqNo,
            ext,
          })
          zip.file(innerName, fileRes.data)
        }

        const zipName = resolveSingleZipName(singleZipPattern, {
          hospChartNo,
          tstReqDtFormatted,
          tstCd,
          reqNo,
        })
        const content = await zip.generateAsync({ type: 'blob' })
        const url = URL.createObjectURL(content)
        const a = document.createElement('a')
        a.href = url
        a.download = `${zipName}.zip`
        a.click()
        URL.revokeObjectURL(url)
      } catch {
        openAlert(t('detail.title'), t('msg.downloadFail'))
      }
    },
    [fileNmPattern, openAlert, selectedRow, singleZipPattern, t],
  )

  return {
    values,
    dataList,
    totalElements,
    page,
    pageSize,
    selectedRow,
    checkedRows,
    setCheckedRows,
    detail,
    masterItems,
    selectedMasterRow,
    setSelectedMasterRow,
    subResults,
    tstItemOptions,
    isFilterOpen,
    sortField,
    sortDir,
    handleChange,
    handleSubmit,
    handleReset,
    handlePageChange,
    handleSort,
    handlePageSizeChange,
    handleQuickDate,
    toggleFilter,
    handleRowSelect,
    handleBatchDownload,
    handleCsvDownload,
    handleDownload,
  }
}

export default useTestResult
