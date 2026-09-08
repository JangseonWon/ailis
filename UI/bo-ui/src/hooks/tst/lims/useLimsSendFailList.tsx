import {
  LimsFailRetryCommand,
  LimsSendFailResponse,
  LimsSendFailSearchParam,
} from '@/core/dto/tst/limsSendFail.dto'
import limsSendFailService from '@/core/services/tst/limsSendFail.service'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

const today = dayjs()
const oneWeekAgo = today.subtract(7, 'day')

const initialValues: LimsSendFailSearchParam = {
  startReqDt: oneWeekAgo.format('YYYY-MM-DD'),
  endReqDt: today.format('YYYY-MM-DD'),
  startSendDt: undefined,
  endSendDt: undefined,
  tstReqNo: undefined,
  tstCd: undefined,
}

const safeDate = (val?: string): string | undefined =>
  val ? dayjs(val).format('YYYY-MM-DD') : undefined

export const useLimsSendFailList = () => {
  const { pageTitle } = usePageManagement('LIMS 전송 실패 목록')
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const [selectedItems, setSelectedItems] = useState<LimsSendFailResponse[]>([])
  const [selectedItem, setSelectedItem] =
    useState<LimsSendFailResponse | null>(null)
  const [isRetrying, setIsRetrying] = useState(false)

  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: LimsSendFailSearchParam
    searchParam: LimsSendFailSearchParam
  }>({ version: 1 })

  const { values, handleChange, searchParam, setValues, setSearchParams } =
    useSearchForm(initialValues, () => {})

  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchParams(draft.searchParam)
      setValues(draft.values)
    }
    isDraftReadyRef.current = true
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam })
  }, [values, searchParam, saveDraft])

  const submitForm = useCallback(async () => {
    setSelectedItems([])
    setSearchParams({
      ...values,
      startReqDt: safeDate(values.startReqDt),
      endReqDt: safeDate(values.endReqDt),
      startSendDt: safeDate(values.startSendDt),
      endSendDt: safeDate(values.endSendDt),
      _rev: Date.now(),
    })
  }, [values, setSearchParams])

  const handleInitialize = useCallback(() => {
    setSelectedItems([])
    setValues(initialValues)
    setSearchParams({ ...initialValues, _rev: Date.now() })
  }, [setValues, setSearchParams])

  const handleRowClick = useCallback((rowData: LimsSendFailResponse) => {
    setSelectedItem(prev =>
      prev?.limsFailId === rowData.limsFailId ? null : rowData
    )
  }, [])

  const executeRetry = useCallback(
    async (command: LimsFailRetryCommand) => {
      setIsRetrying(true)
      try {
        await limsSendFailService.retryLimsFailLogs(command)
        openAlert('완료', '재전송 요청이 완료되었습니다.')
        setSelectedItems([])
        setSearchParams({
          ...values,
          startReqDt: safeDate(values.startReqDt),
          endReqDt: safeDate(values.endReqDt),
          startSendDt: safeDate(values.startSendDt),
          endSendDt: safeDate(values.endSendDt),
          _rev: Date.now(),
        })
      } catch {
        openAlert('오류', '재전송 중 오류가 발생했습니다.')
      } finally {
        setIsRetrying(false)
      }
    },
    [openAlert, values, setSearchParams]
  )

  const handleRetrySelected = useCallback(async () => {
    if (selectedItems.length === 0) {
      openAlert('알림', '재전송할 항목을 선택해주세요.')
      return
    }
    openConfirm(
      '재전송 확인',
      `선택한 ${selectedItems.length}건을 재전송하시겠습니까?`,
      () =>
        executeRetry({
          limsFailIds: selectedItems.map(item => item.limsFailId),
        })
    )
  }, [selectedItems, openAlert, openConfirm, executeRetry])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '의뢰일자',
        field: 'tstReqDt',
        body: (rowData: LimsSendFailResponse) => rowData.tstReqDt ?? '',
      },
      {
        header: '의뢰번호',
        field: 'tstReqNo',
      },
      {
        header: '검사코드',
        field: 'tstCd',
      },
      {
        header: 'HTTP',
        field: 'httpStatus',
        body: (rowData: LimsSendFailResponse) =>
          rowData.httpStatus ? String(rowData.httpStatus) : '',
      },
      {
        header: '처리완료',
        field: 'resolvedYn',
        style: { width: '80px' },
        body: (rowData: LimsSendFailResponse) =>
          rowData.resolvedYn ? 'Y' : 'N',
      },
      {
        header: '전송일시',
        field: 'createDtime',
        body: (rowData: LimsSendFailResponse) =>
          rowData.createDtime
            ? dayjs(rowData.createDtime).format('YYYY-MM-DD HH:mm:ss')
            : '',
      },
    ],
    []
  )

  return {
    pageTitle,
    values,
    handleChange,
    searchParam,
    submitForm,
    handleInitialize,
    dtColumns,
    selectedItems,
    setSelectedItems,
    selectedItem,
    handleRowClick,
    handleRetrySelected,
    isRetrying,
    limsSendFailService,
  }
}
