import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import holyYearService from '@/core/services/system/holyYear.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useSWRApi from '@hooks/shared/api/useSWRApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import dayjs from 'dayjs'
import { useCallback, useMemo, useRef, useState } from 'react'

const currentYear = dayjs().format('YYYY')

const initialSearchValues: HolyYearSearchParam = {
  applyYear: currentYear,
}

export const useHolyYearManagement = () => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { openDialog: openHolyYearDetailDlg } = useDialog(
    DialogType.HolyYearDetailDlg
  )
  const [selected, setSelected] = useState<HolyYearResponse[]>([])
  const [isImporting, setIsImporting] = useState(false)

  const { searchParam, setSearchParams } = useSearchForm(
    initialSearchValues,
    () => {
      setSelected([])
    }
  )

  const handleApplyYearChange = useCallback(
    (applyYear: string) => {
      setSearchParams({ applyYear })
      setSelected([])
    },
    [setSearchParams]
  )

  const swrKey = useMemo(
    () =>
      `/api/base/holy-year?applyYear=${searchParam.applyYear ?? ''}`,
    [searchParam.applyYear]
  )

  const {
    data: holyYears = [],
    mutate,
  } = useSWRApi<HolyYearSearchParam, HolyYearResponse[]>({
    key: swrKey,
    api: holyYearService.getHolyYears,
    params: searchParam,
    config: {
      revalidateOnFocus: false,
      revalidateOnReconnect: true,
    },
  })

  const refreshTable = useCallback(() => {
    mutate()
    setSelected([])
  }, [mutate])

  const gridRefreshRef = useRef<(() => void) | null>(null)

  const onGridRefreshReady = useCallback((refresh: () => void) => {
    gridRefreshRef.current = refresh
  }, [])

  const refreshAll = useCallback(() => {
    refreshTable()
    gridRefreshRef.current?.()
  }, [refreshTable])

  const { callApi: deleteHolyYear } = useApi({
    api: (holyId: number) => holyYearService.delete(holyId),
  })

  const handleDeleteAction = useCallback(async () => {
    if (selected.length === 0) {
      openAlert('알림', '삭제할 항목을 선택해주세요.')
      return
    }
    try {
      await Promise.all(selected.map(row => deleteHolyYear(row.holyId)))
      openAlert('성공', '삭제되었습니다.')
      refreshAll()
    } catch {
      openAlert('오류', '삭제 중 오류가 발생했습니다.')
    }
  }, [selected, deleteHolyYear, refreshAll, openAlert])

  const { callApi: importHolidaysApi } = useApi({
    api: (data: HolyYearImportCommand) => holyYearService.importHolidays(data),
    onSuccess: (res: HolyYearImportResponse) => {
      openAlert(
        '성공',
        `신규 ${res.insertedCount}건 등록, ${res.updatedCount}건 갱신되었습니다.`
      )
      refreshAll()
    },
  })

  const handleImportHolidays = useCallback(async () => {
    const applyYear = searchParam.applyYear ?? currentYear
    await openConfirm(
      '공휴일 가져오기',
      `${applyYear}년 공휴일 정보를 가져와 등록하시겠습니까?`,
      async () => {
        setIsImporting(true)
        try {
          await importHolidaysApi({ applyYear })
        } finally {
          setIsImporting(false)
        }
      }
    )
  }, [searchParam.applyYear, importHolidaysApi, openConfirm])

  const yearOptions = useMemo(() => {
    const base = Number(currentYear)
    return Array.from({ length: 11 }, (_, i) => base - 5 + i).map(year => ({
      label: `${year}`,
      value: `${year}`,
    }))
  }, [])

  const handleCalendarSelectDate = useCallback(
    (date: Date) => {
      openHolyYearDetailDlg({
        dialogKind: 'create',
        data: {
          holyDt: dayjs(date).format('YYYY-MM-DD'),
          applyYear: dayjs(date).format('YYYY'),
          refreshHolyYear: refreshAll,
        },
      })
    },
    [openHolyYearDetailDlg, refreshAll]
  )

  const handleCalendarSelectEvent = useCallback(
    (holy: HolyYearResponse) => {
      openHolyYearDetailDlg({
        dialogKind: 'modify',
        data: {
          ...holy,
          refreshHolyYear: refreshAll,
        },
      })
    },
    [openHolyYearDetailDlg, refreshAll]
  )

  const columns: EditorColumnProps[] = useMemo(
    () => [
      {
        header: '공휴일명',
        field: 'holyNm',
      },
      {
        header: '공휴일일자',
        field: 'holyDt',
        style: { width: '140px' },
        body: (rowData: HolyYearResponse) =>
          rowData.holyDt ? dayjs(rowData.holyDt).format('YYYY-MM-DD') : '',
      },
      {
        header: '적용연도',
        field: 'applyYear',
        style: { width: '100px' },
      },
      {
        header: '사용여부',
        field: 'useYn',
        style: { width: '100px' },
        body: (rowData: HolyYearResponse) =>
          rowData.useYn ? '사용' : '미사용',
      },
    ],
    []
  )

  return {
    searchParam,
    holyYears,
    selected,
    setSelected,
    columns,
    yearOptions,
    handleApplyYearChange,
    handleDeleteAction,
    onGridRefreshReady,
    handleCalendarSelectDate,
    handleCalendarSelectEvent,
    isImporting,
    handleImportHolidays,
  }
}
