import {PatientHstResponse, PatientHstSearchParam,} from '@/core/dto/tst/patient.dto'
import patientService from '@/core/services/tst/patient.service'
import {useSystemCode} from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import {useFormik} from 'formik'
import {ColumnProps} from 'primereact/column'
import {useCallback, useEffect, useRef, useState} from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'

const today = dayjs()
const oneWeekAgo = today.subtract(1, 'week')

export const usePatientDeleteList = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: PatientHstSearchParam
    searchParam: PatientHstSearchParam
  }>({ version: 1 })

  const pageTitle = '수진자 삭제 리스트'

  const { getSystemCodeName } = useSystemCode(['RQDV', 'RQST'])
  // 1. 초기값 설정
  const initialValues: PatientHstSearchParam = {
    startTstReqDt: oneWeekAgo.format('YYYY-MM-DD'),
    endTstReqDt: today.format('YYYY-MM-DD'),
    startTstReqNo: undefined,
    endTstReqNo: undefined,
    startWorkDt: undefined,
    endWorkDt: undefined,
  }

  // 2. Formik 설정
  const formik = useFormik({
    initialValues,
    onSubmit: values => {
      setSearchParam(values)
    },
  })

  const {
    values,
    handleChange: formikHandleChange,
    submitForm,
    resetForm,
  } = formik

  // 3. Date 처리 핸들러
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

  // 4. 검색 파라미터 상태
  const [searchParam, setSearchParam] =
    useState<PatientHstSearchParam>(initialValues)

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      formik.setValues(draft.values)
      setSearchParam(draft.searchParam)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({ values, searchParam })
  }, [values, searchParam, saveDraft])

  // 5. 초기화 핸들러
  const handleInitialize = useCallback(() => {
    resetForm()
    setSearchParam(initialValues)
  }, [resetForm, initialValues])

  // 6. DataTable 컬럼 정의
  const dtColumns: ColumnProps[] = [
    {
      header: '구분',
      field: 'tstReqDivCd',
      style: { width: '60px' },
      body: (rowData: PatientHstResponse) =>
        getSystemCodeName('RQDV', rowData.tstReqDivCd),
    },
    {
      header: '단계',
      field: 'tstReqStatCd',
      style: { width: '100px' },
      body: (rowData: PatientHstResponse) =>
        getSystemCodeName('RQST', rowData.tstReqStatCd),
    },
    {
      header: '의뢰일자',
      field: 'tstReqDt',
      style: { width: '130px' },
      body: (rowData: PatientHstResponse) => {
        return rowData.tstReqDt
          ? dayjs(rowData.tstReqDt).format('YYYY-MM-DD')
          : ''
      },
    },
    {
      header: '의뢰번호',
      field: 'tstReqNo',
      style: { width: '130px' },
    },
    {
      header: '고객코드',
      field: 'custCd',
      style: { width: '130px' },
    },
    {
      header: '고객명',
      field: 'custNm',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '직접거래처',
      field: 'directAcctNm',
      style: { width: '130px' },
    },
    {
      header: '수진자',
      field: 'patNm',
      style: { width: '120px' },
    },
    {
      header: '삭제사유',
      field: 'hstMemo',
    },
    {
      header: '삭제일시',
      field: 'workDtime',
      style: { width: '130px' },
      body: (rowData: PatientHstResponse) => {
        return rowData.workDtime
          ? dayjs(rowData.workDtime).format('YYYY-MM-DD HH:mm:ss')
          : ''
      },
    },
  ]

  return {
    pageTitle,
    values,
    searchParam,
    handleChange,
    submitForm,
    handleInitialize,
    dtColumns,
    patientService,
  }
}
