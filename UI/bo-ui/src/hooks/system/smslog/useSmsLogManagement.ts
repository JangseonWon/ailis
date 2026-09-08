import { FormBtn } from '@/components'
import { SmsLogResponse, SmsLogSearchParam } from '@/core/dto/system/smslog.dto'
import { smsLogService } from '@/core/services/system/smslog.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

const today = dayjs()
const oneWeekAgo = today.subtract(1, 'week')

export const useSmsLogManagement = () => {
  const { pageTitle } = usePageManagement('SMS 발송로그')

  const isDraftReadyRef = useRef(false)

  const [dateRange, setDateRange] = useState<string>('1주일')

  const { openDialog } = useDialog(DialogType.SmsLogDetailDlg)

  const initialValues: SmsLogSearchParam = {
    patNm: '',
    custNm: '',
    smsMsg: '',
    sendSuccYn: undefined,
    startDate: oneWeekAgo.format('YYYY-MM-DD'),
    endDate: today.format('YYYY-MM-DD'),
  }

  const formik = useFormik({
    initialValues: initialValues,
    onSubmit: values => {
      setSearchParam(values)
    },
  })

  const { values, handleChange, setFieldValue, submitForm, resetForm } = formik

  const [searchParam, setSearchParam] =
    useState<SmsLogSearchParam>(initialValues)

  const { getDraft, saveDraft } = usePageDraft<{
    values: SmsLogSearchParam
    searchParam: SmsLogSearchParam
    dateRange: string
  }>({ version: 1 })

  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      formik.setValues(draft.values)
      setSearchParam(draft.searchParam)
      setDateRange(draft.dateRange)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam, dateRange })
  }, [values, searchParam, dateRange])

  const handleDateRangeChange = useCallback(
    (e: { value: string }) => {
      const option = e.value
      setDateRange(option)

      const now = dayjs()
      let pastDate = now
      if (option === '1주일') pastDate = now.subtract(1, 'week')
      else if (option === '2주일') pastDate = now.subtract(2, 'week')

      formik.setFieldValue('startDate', pastDate.format('YYYY-MM-DD'))
      formik.setFieldValue('endDate', now.format('YYYY-MM-DD'))
    },
    [formik.setFieldValue]
  )

  const handleInitialize = useCallback(() => {
    resetForm()
    setDateRange('1주일')
    const now = dayjs()
    const weekAgo = now.subtract(1, 'week')
    setFieldValue('startDate', weekAgo.format('YYYY-MM-DD'))
    setFieldValue('endDate', now.format('YYYY-MM-DD'))
    setSearchParam(initialValues)
  }, [resetForm, setFieldValue])

  const handleRowSelect = useCallback(
    (rowData: SmsLogResponse) => {
      openDialog({ dialogKind: 'detail', data: rowData })
    },
    [openDialog]
  )

  const sendSuccYnOptions = [
    { label: '전체', value: undefined },
    { label: '성공', value: true },
    { label: '실패', value: false },
  ]

  const handleExcelDownload = useCallback(async () => {
    const response = await smsLogService.getSmsLogExcel(searchParam)
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `SMS발송로그_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [searchParam])

  const dtTopBtns = useMemo(
    () =>
      [
        {
          key: 'excel',
          txt: '엑셀 다운로드',
          action: handleExcelDownload,
        },
      ] as FormBtn[],
    [handleExcelDownload]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '36px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '수신번호',
        field: 'smsRecvNo',
        style: { width: '120px' },
      },
      {
        header: 'SMS내용',
        field: 'smsMsg',
        style: { maxWidth: '250px' },
        body: (rowData: SmsLogResponse) =>
          React.createElement(
            'span',
            {
              style: {
                display: 'block',
                whiteSpace: 'nowrap',
                overflow: 'hidden',
                textOverflow: 'ellipsis',
              },
              title: rowData.smsMsg ?? '',
            },
            rowData.smsMsg ?? ''
          ),
      },
      {
        header: '의뢰일자',
        field: 'tstReqDt',
        style: { width: '100px' },
      },
      {
        header: '의뢰번호',
        field: 'tstReqNo',
        style: { width: '80px' },
      },
      {
        header: '수진자명',
        field: 'patNm',
        style: { width: '100px' },
      },
      {
        header: '고객명',
        field: 'custNm',
        style: { width: '120px' },
      },
      {
        header: '전송성공여부',
        field: 'sendSuccYn',
        style: { width: '100px' },
        body: (rowData: SmsLogResponse) =>
          React.createElement(
            'span',
            {
              style: {
                color: rowData.sendSuccYn ? '#16a34a' : '#dc2626',
                fontWeight: 600,
              },
            },
            rowData.sendSuccYn ? 'Y' : 'N'
          ),
      },
      {
        header: '전송자',
        field: 'creatorNm',
        style: { width: '100px' },
        body: (rowData: SmsLogResponse) =>
          rowData.creatorNm ?? rowData.creator ?? '',
      },
      {
        header: '발송일시',
        field: 'createDtime',
        style: { width: '150px' },
        body: (rowData: SmsLogResponse) =>
          rowData.createDtime?.replace('T', ' ').split('.')[0] ?? '',
      },
    ],
    []
  )

  return {
    formik,
    pageTitle,
    dtColumns,
    dtTopBtns,
    values,
    searchParam,
    handleChange,
    setFieldValue,
    submitForm,
    handleInitialize,
    dateRange,
    handleDateRangeChange,
    handleRowSelect,
    sendSuccYnOptions,
    smsLogService,
  }
}
