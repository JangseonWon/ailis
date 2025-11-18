import {
  LoginLogResponse,
  LoginLogSearchParam,
} from '@/core/dto/system/accesslog.dto'
import { accessLogService } from '@/core/services/system/accesslog.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useState } from 'react'

const today = dayjs()
const oneWeekAgo = today.subtract(1, 'week')

export const useAccessLogManagement = () => {
  const pageTitle = '접속로그'

  const [selectedUserId, setSelectedUserId] = useState<string | null>(null)
  const [selectedLog, setSelectedLog] = useState<LoginLogResponse | null>(null)
  const [dateRange, setDateRange] = useState<string>('1주일')

  const initialValues: LoginLogSearchParam = {
    userNm: '',
    startDate: oneWeekAgo.format('YYYY-MM-DD'),
    endDate: today.format('YYYY-MM-DD'),
  }

  const formik = useFormik({
    initialValues: initialValues,
    onSubmit: values => {
      setSearchParam(values)
    },
  })

  const {
    values,
    handleChange: formikHandleChange,
    setFieldValue,
    submitForm,
    resetForm,
  } = formik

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

  const [searchParam, setSearchParam] =
    useState<LoginLogSearchParam>(initialValues)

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
    setSelectedUserId(null)
  }, [resetForm, setFieldValue, initialValues])

  useEffect(() => {
    handleDateRangeChange({ value: '1주일' })
  }, [handleDateRangeChange])

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '사용자아이디',
      field: 'userId',
    },
    {
      header: '사용자명',
      field: 'userNm',
    },
    {
      header: '직급',
      field: 'position',
    },
    {
      header: '접속횟수',
      field: 'loginCount',
      style: { width: '120px' },
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '접속 IP',
      field: 'accessIpAddr',
    },
    {
      header: 'MAC Address',
      field: 'macAddr',
    },
    {
      header: '로그인일시',
      field: 'loginDtime',
      style: { width: '150px' },
      body: (rowData: LoginLogResponse) => {
        if (rowData.loginDtime) {
          return dayjs(rowData.loginDtime).format('YYYY-MM-DD HH:mm')
        }
        return ''
      },
    },
  ]

  const handleRowSelect = (e: { data: LoginLogResponse }) => {
    setSelectedLog(e.data)
    setSelectedUserId(e.data.userId)
  }

  return {
    formik,
    pageTitle,
    dtColumns,
    dtColumns2,
    values,
    searchParam,
    handleChange,
    setFieldValue,
    submitForm,
    handleInitialize,
    dateRange,
    handleDateRangeChange,
    accessLogService,
    selectedUserId,
    selectedLog,
    handleRowSelect,
  }
}
