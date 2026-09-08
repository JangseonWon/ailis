import { BatchRunSearchParam } from '@/core/dto/system/batch.dto'
import batchService from '@/core/services/system/batch.service'
import { pageDefaultParams } from '@components/shared/datatable/ApiDataTableSWR'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import duration from 'dayjs/plugin/duration'
import { ColumnProps } from 'primereact/column'
import { useCallback, useMemo, useState } from 'react'

dayjs.extend(duration) // Extend dayjs with the plugin

const initialSearchValues: BatchRunSearchParam = {
  picId: undefined,
  bzDivCd: undefined,
  startDtime: dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  endDtime: dayjs().format('YYYY-MM-DD'),
  page: pageDefaultParams.page,
  size: pageDefaultParams.size,
}

export const useBatchResult = () => {
  const { pageTitle } = usePageManagement('배치실행결과')
  const { useCodeOptions, getSystemCodeName } = useSystemCode(['BT', 'BS'])
  const bdOptions = useCodeOptions('BT')
  const [dateRange, setDateRange] = useState('1주일')

  const { values, handleChange, submitForm, searchParam, setValues } =
    useSearchForm(initialSearchValues, submitValues => {})

  const handleInitializeSearch = useCallback(() => {
    setValues(initialSearchValues)
    setDateRange('1주일')
  }, [setValues])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '40px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '작업명',
        field: 'jobName',
      },
      {
        header: '작업종류',
        field: 'bzDivCd',
        style: { width: '180px' },
        body: (rowData: any) => getSystemCodeName('BT', rowData.bzDivCd),
      },
      {
        header: '작업상태',
        field: 'batchStatCd',
        style: { width: '120px' },
        body: (rowData: any) => getSystemCodeName('BS', rowData.batchStatCd),
      },
      {
        header: '시작일시',
        field: 'startDtime',
        style: { width: '150px' },
        body: (rowData: any) =>
          rowData.startDtime
            ? dayjs(rowData.startDtime).format('YYYY-MM-DD HH:mm:ss')
            : '',
      },
      {
        header: '종료일시',
        field: 'endDtime',
        style: { width: '150px' },
        body: (rowData: any) =>
          rowData.endDtime
            ? dayjs(rowData.endDtime).format('YYYY-MM-DD HH:mm:ss')
            : '',
      },
      {
        header: '총 소요시간',
        field: 'totalElapsedTime',
        style: { width: '150px' },
        body: (rowData: any) => {
          if (rowData.startDtime && rowData.endDtime) {
            const start = dayjs(rowData.startDtime)
            const end = dayjs(rowData.endDtime)
            const diffMilliseconds = end.diff(start)

            // Calculate total seconds, rounding to the nearest second
            const totalSeconds = Math.round(diffMilliseconds / 1000)

            const displayHours = Math.floor(totalSeconds / 3600)
            const remainingSecondsAfterHours = totalSeconds % 3600
            const displayMinutes = Math.floor(remainingSecondsAfterHours / 60)
            const displaySeconds = remainingSecondsAfterHours % 60

            return `${displayHours}시간 ${displayMinutes}분 ${displaySeconds}초`
          }
          return ''
        },
      },
      {
        header: '처리건수',
        field: 'procCnt',
        style: { width: '100px' },
      },
    ],
    [getSystemCodeName]
  )

  const rowClassName = useCallback(
    (data: any) =>
      data.batchStatCd === 'FAILED' ? 'bg-grid-cell-bg-primary' : '',
    []
  )

  return {
    pageTitle,
    values,
    handleChange,
    submitForm,
    searchParam,
    handleInitializeSearch,
    dtColumns,
    rowClassName,
    bdOptions,
    batchService,
    dateRange,
    setDateRange,
    getSystemCodeName,
  }
}
