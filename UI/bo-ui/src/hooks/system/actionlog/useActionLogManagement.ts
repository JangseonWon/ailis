import {
  ActionLogResponse,
  ActionLogSearchParam,
} from '@/core/dto/system/actionlog.dto'
import { actionLogService } from '@/core/services/system/actionlog.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

const today = dayjs()
const oneWeekAgo = today.subtract(1, 'week')

export const useActionLogManagement = () => {
  const { pageTitle } = usePageManagement('사용자 활동로그')

  const [dateRange, setDateRange] = useState<string>('1주일')

  const initialValues: ActionLogSearchParam = {
    userNm: '',
    startDate: oneWeekAgo.format('YYYY-MM-DD'),
    endDate: today.format('YYYY-MM-DD'),
    scrnNm: '',
  }

  const formik = useFormik({
    initialValues: initialValues,
    onSubmit: values => {
      setSearchParam(values)
    },
  })

  const { values, handleChange, setFieldValue, submitForm, resetForm } = formik

  const [searchParam, setSearchParam] =
    useState<ActionLogSearchParam>(initialValues)

  const handleDateRangeChange = useCallback(
    (e: { value: string }) => {
      const option = e.value
      setDateRange(option)

      const today = dayjs()
      let pastDate = today
      if (option === '1주일') pastDate = today.subtract(1, 'week')
      else if (option === '2주일') pastDate = today.subtract(2, 'week')

      formik.setFieldValue('startDt', pastDate.format('YYYY-MM-DD'))
      formik.setFieldValue('endDt', today.format('YYYY-MM-DD'))
    },
    [formik.setFieldValue]
  )

  const handleInitialize = useCallback(() => {
    resetForm()
    setDateRange('1주일')
    const today = dayjs()
    const oneWeekAgo = today.subtract(1, 'week')
    setFieldValue('startDate', oneWeekAgo.format('YYYY-MM-DD'))
    setFieldValue('endDate', today.format('YYYY-MM-DD'))
    setSearchParam(initialValues)
  }, [resetForm, setFieldValue, initialValues])

  useEffect(() => {
    handleDateRangeChange({ value: '1주일' })
  }, [handleDateRangeChange])

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '36px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '부서코드',
        field: 'deptCd',
        style: { width: '100px' },
      },
      {
        header: '부서명',
        field: 'deptNm',
      },
      {
        header: '사용자아이디',
        field: 'userId',
        style: { width: '100px' },
      },
      {
        header: '사용자명',
        field: 'userNm',
        style: { width: '100px' },
      },
      {
        header: '화면아이디',
        field: 'scrnId',
      },
      {
        header: '화면명',
        field: 'scrnNm',
      },
      {
        header: '접속 IP',
        field: 'accessIpAddr',
      },
      {
        header: 'MAC Address',
        field: 'accessMacAddr',
      },
      {
        header: '사용일시',
        field: 'createDtime',
        body: (rowData: ActionLogResponse) => {
          if (rowData.createDtime) {
            return dayjs(rowData.createDtime).format('YYYY-MM-DD HH:mm')
          }
          return ''
        },
      },
      {
        header: '이벤트 내용',
        field: 'evntCont',
        style: { width: '100px' },
      },
      {
        header: '다운로드 파일명',
        field: 'downFileNm',
      },
      {
        header: 'Request Paramater',
        field: 'reqParam',
      },
      {
        header: 'API URL',
        field: 'apiUrl',
        style: { width: '120px' },
      },
    ],
    []
  )

  return {
    formik,
    pageTitle,
    dtColumns,
    values,
    searchParam,
    handleChange,
    setFieldValue,
    submitForm,
    handleInitialize,
    dateRange,
    handleDateRangeChange,
    actionLogService,
  }
}
