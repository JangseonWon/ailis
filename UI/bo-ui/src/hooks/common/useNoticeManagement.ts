import { FormBtn } from '@/components'
import {
  NotificationResponse,
  NotificationSearchParam,
} from '@/core/dto/shared/common.dto'
import commonService from '@/core/services/shared/common.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useNoticeStore } from '@store/useNoticeStore'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'

const today = dayjs()
const oneWeekAgo = today.subtract(1, 'week')

const initialSearchValues: NotificationSearchParam = {
  readYn: undefined,
  startDate: oneWeekAgo.format('YYYY-MM-DD'),
  endDate: today.format('YYYY-MM-DD'),
  creator: undefined,
}

export const useNoticeManagement = () => {
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: NotificationSearchParam
    searchParam: NotificationSearchParam
  }>({ version: 1 })

  const { pageTitle } = usePageManagement('알림관리')
  const [selectedRows, setSelectedRows] = useState<NotificationResponse[]>([])
  const { fetchUnreadCount } = useNoticeStore()
  const [dateRange, setDateRange] = useState('1주일')

  const {
    values,
    handleChange: formikHandleChange,
    setValues,
    searchParam,
    formik,
    setSearchParams,
  } = useSearchForm(initialSearchValues, () => {})

  // 검색 실행
  const handleSearch = useCallback(async () => {
    const apiValues: NotificationSearchParam = {
      ...values,
      creator: values.creator || undefined,
    }
    setSearchParams(apiValues)
  }, [values, setSearchParams])

  // 모든 알림 읽음 처리 API
  const { callApi: markAllAsReadApi } = useApi({
    api: commonService.markAllAsRead,
    onSuccess: () => {
      openAlert('성공', '모든 알림을 읽음 처리했습니다.')
      handleSearch()
      fetchUnreadCount()
      setSelectedRows([])
    },
    onError: error => {
      console.error('Failed to mark all as read:', error)
      openAlert('오류', '모든 알림 읽음 처리에 실패했습니다.')
    },
  })

  // 초기 검색 파라미터 설정 (마운트 시 한 번만)
  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParams(draft.searchParam)
    } else {
      setSearchParams(initialSearchValues)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam })
  }, [values, searchParam, saveDraft])

  // 검색 폼 초기화
  const handleInitialize = useCallback(() => {
    setValues(initialSearchValues)
    setDateRange('1주일')
    setSearchParams(initialSearchValues)
  }, [setValues, setSearchParams])

  // 폼 입력 변경 핸들러
  const handleChange = useCallback(
    (
      e:
        | React.ChangeEvent<HTMLInputElement>
        | { target: { name: string; value: any } }
    ) => {
      if (e.target.value instanceof Date) {
        const formattedDate = dayjs(e.target.value).format('YYYY-MM-DD')
        formik.setFieldValue(e.target.name, formattedDate)
      } else {
        formikHandleChange(e as React.ChangeEvent<HTMLInputElement>)
      }
    },
    [formik, formikHandleChange]
  )

  // 모든 알림 읽음 처리 핸들러
  const handleMarkAsRead = useCallback(async () => {
    if (!(await openConfirm('확인', '모든 알림을 읽음 처리하시겠습니까?'))) {
      return
    }
    markAllAsReadApi(undefined)
  }, [markAllAsReadApi])

  // 날짜 범위 변경 핸들러
  const handleDateRangeChange = useCallback(
    (e: { value: string }) => {
      const range = e.value
      setDateRange(range)
      const today = dayjs()
      let pastDate = dayjs()

      if (range === '1주일') {
        pastDate = today.subtract(1, 'week')
      } else if (range === '2주일') {
        pastDate = today.subtract(2, 'week')
      }

      formik.setFieldValue('startDate', pastDate.format('YYYY-MM-DD'))
      formik.setFieldValue('endDate', today.format('YYYY-MM-DD'))
    },
    [formik]
  )

  // 버튼 리스트 정의
  const topBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'add',
        txt: '읽음처리',
        action: handleMarkAsRead,
      },
    ],
    [handleMarkAsRead]
  )

  // 테이블 컬럼 정의
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '36px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '알림내용',
        field: 'ntcnCont',
        style: { width: '1200px' },
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '등록자',
        field: 'creator',
        style: { width: '100px' },
      },
      {
        header: '등록일시',
        field: 'createDtime',
        style: { width: '200px' },
        body: (rowData: NotificationResponse) => {
          if (rowData.createDtime) {
            return dayjs(rowData.createDtime).format('YYYY-MM-DD HH:mm:ss')
          }
          return ''
        },
      },
      {
        header: '읽음',
        field: 'readYn',
        style: { width: '80px' },
        body: (rowData: NotificationResponse) => {
          const isRead = rowData.readYn
          return isRead ? '읽음' : '읽지않음'
        },
      },
    ],
    []
  )

  return {
    pageTitle,
    dtColumns,
    values,
    searchParam,
    topBtns,
    handleChange,
    setFieldValue: formik.setFieldValue,
    submitForm: handleSearch,
    setValues,
    selectedRows,
    setSelectedRows,
    commonService,
    dateRange,
    handleDateRangeChange,
    handleInitialize,
  }
}
