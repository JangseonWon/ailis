import { FormBtn } from '@/components'
import {
  CustListResponse,
  CustSearchParam,
} from '@/core/dto/customer/customer.dto'
import customerService from '@/core/services/customer/customer.service'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import dayjs from 'dayjs'
import isSameOrAfter from 'dayjs/plugin/isSameOrAfter'
import { ColumnProps } from 'primereact/column'
import * as yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'

dayjs.extend(isSameOrAfter)

const initialSearchValues: CustSearchParam = {
  bzoffiCd: '',
  custCdNm: '',
  custCd: '',
  rprsCustCdNm: '',
  rprsCustCd: '',
  custStatCd: '',
  regStartDt: null,
  regEndDt: null,
  empUserIdNm: '',
  empUserId: '',
  custDivCd: '',
  asrtCd: '',
  medicalSubj: '',
  bizrno: '',
  careInstNo: '',
  cntrStartDt: null,
  cntrEndDt: null,
  cntrEndStartDt: null,
  cntrEndEndDt: null,
  recntrMonth: '',
  frgnAcctYn: undefined,
  studyProjCustYn: undefined,
  sapCustCd: '',
  custTypeCd: '',
}

const advancedSearchKeys = [
  'asrtCd',
  'medicalSubj',
  'bizrno',
  'careInstNo',
  'cntrStartDt',
  'cntrEndDt',
  'cntrEndStartDt',
  'cntrEndEndDt',
  'recntrMonth',
  'frgnAcctYn',
  'studyProjCustYn',
  'sapCustCd',
  'custTypeCd',
] as const

const omitAdvancedSearchValues = (
  values: CustSearchParam
): CustSearchParam => {
  const nextValues: Partial<CustSearchParam> = { ...values }
  advancedSearchKeys.forEach(key => {
    delete nextValues[key]
  })
  return nextValues as CustSearchParam
}

export const useCustomerManagement = () => {
  const pageTitle = '고객관리'

  // useDialog 훅 호출
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const { systemCodes, getSystemCodeName, useCodeOptions } = useSystemCode([
    'CSST',
    'CSTP',
    'ASRT',
    'CSDV',
    'MDSB',
    // TabCustomerBasic 코드 프리로드 (상세 진입 시 배치 분리 방지)
    'PMMT',
    'CSMT',
    'SPUM',
    'UN',
    'CRCY',
    'LG',
    'RQDV',
  ])
  const csstOptions = useCodeOptions('CSST') // 고객상태
  const csdvOptions = useCodeOptions('CSDV') // 고객구분
  const asrtOptions = useCodeOptions('ASRT') // 종별등급
  const cstpOptions = useCodeOptions('CSTP') // 고객유형
  const mdsbOptions = useCodeOptions('MDSB') // 진료과목

  const custStatusOptions = useMemo(() => {
    return [{ label: '전체', value: '' }, ...csstOptions]
  }, [csstOptions])

  const custDivOptions = useMemo(() => {
    return [{ label: '전체', value: '' }, ...csdvOptions]
  }, [csdvOptions])

  const custHospTypeOptions = useMemo(() => {
    return [{ label: '전체', value: '' }, ...asrtOptions]
  }, [asrtOptions])

  const custTypeOptions = useMemo(() => {
    return [{ label: '전체', value: '' }, ...cstpOptions]
  }, [cstpOptions])

  const mediSubjTypeOptions = useMemo(() => {
    return [{ label: '전체', value: '' }, ...mdsbOptions]
  }, [mdsbOptions])

  // 사용여부 옵션
  const YnOptions = useMemo(
    () => [
      { label: '전체', value: undefined },
      { label: 'Y', value: true },
      { label: 'N', value: false },
    ],
    []
  )
  // 재계약월
  const renewMonthOptions = useMemo(() => {
    const options = [{ label: '전체', value: '' }]
    for (let i = 1; i <= 12; i++) {
      options.push({ label: `${i}월`, value: String(i) })
    }
    return options
  }, [])

  const validationSchema = yup.object().shape({
    regEndDt: yup
      .string()
      .nullable()
      .when('regStartDt', {
        is: (regStartDt: string) => regStartDt,
        then: schema =>
          schema.test(
            'is-after-regStartDt',
            '등록 종료일은 등록 시작일보다 빠를 수 없습니다.',
            function (regEndDt) {
              const { regStartDt } = this.parent
              if (!regStartDt || !regEndDt) return true
              return dayjs(regEndDt).isSameOrAfter(dayjs(regStartDt))
            }
          ),
      }),
    cntrEndDt: yup
      .string()
      .nullable()
      .when('cntrStartDt', {
        is: (cntrStartDt: string) => cntrStartDt,
        then: schema =>
          schema.test(
            'is-after-cntrStartDt',
            '계약 종료일은 계약 시작일보다 빠를 수 없습니다.',
            function (cntrEndDt) {
              const { cntrStartDt } = this.parent
              if (!cntrStartDt || !cntrEndDt) return true
              return dayjs(cntrEndDt).isSameOrAfter(dayjs(cntrStartDt))
            }
          ),
      }),
    cntrEndEndDt: yup
      .string()
      .nullable()
      .when('cntrEndStartDt', {
        is: (cntrEndStartDt: string) => cntrEndStartDt,
        then: schema =>
          schema.test(
            'is-after-cntrEndStartDt',
            '계약 종료일의 종료일은 계약 종료일의 시작일보다 빠를 수 없습니다.',
            function (cntrEndEndDt) {
              const { cntrEndStartDt } = this.parent
              if (!cntrEndStartDt || !cntrEndEndDt) return true
              return dayjs(cntrEndEndDt).isSameOrAfter(dayjs(cntrEndStartDt))
            }
          ),
      }),
  })

  const { pathname } = useLocation()
  const navigate = useNavigate()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    values,
    handleChange: formikHandleChange,
    searchParam,
    setValues,
    formik,
    setSearchParamOnly,
  } = useSearchForm(initialSearchValues, () => {}, { validationSchema })

  const [isAccrdToggle, setIsAccrdToggle] = useState(false)
  const [submittedIsAccrdToggle, setSubmittedIsAccrdToggle] = useState(false)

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

  const handleInitializeSearch = () => {
    setValues(initialSearchValues)
    setCustCdNmDisplay('')
    setRprsCustCdNmDisplay('')
    setEmpUserIdNmDisplay('')
  }

  const submitForm = useCallback(async () => {
    const submitValues = isAccrdToggle
      ? formik.values
      : omitAdvancedSearchValues(formik.values)
    const errors = await formik.validateForm(submitValues)
    if (Object.keys(errors).length > 0) {
      formik.setTouched(
        Object.keys(errors).reduce(
          (acc, key) => {
            acc[key as keyof CustSearchParam] = true
            return acc
          },
          {} as { [K in keyof CustSearchParam]?: boolean }
        ),
        true
      )
      const firstErrorKey = Object.keys(errors)[0] as keyof typeof errors
      const firstError = errors[firstErrorKey]
      if (typeof firstError === 'string') {
        openAlert('알림', firstError)
      }
      return
    }
    const cleanedValues = Object.fromEntries(
      Object.entries(submitValues).filter(
        ([, value]) => value !== null && value !== undefined
      )
    ) as CustSearchParam
    setSearchParamOnly(cleanedValues)
    setSubmittedIsAccrdToggle(isAccrdToggle)
  }, [formik, isAccrdToggle, setSearchParamOnly, openAlert])

  const [salesOfficeOptions, setSalesOfficeOptions] = useState<
    { label: string; value: string }[]
  >([])
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [rprsCustCdNmDisplay, setRprsCustCdNmDisplay] = useState('')
  const [empUserIdNmDisplay, setEmpUserIdNmDisplay] = useState('')
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: CustSearchParam
    searchParam: CustSearchParam
    isAccrdToggle: boolean
    custCdNmDisplay: string
    rprsCustCdNmDisplay: string
    empUserIdNmDisplay: string
  }>({
    version: 1,
  })

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchParamOnly(draft.searchParam)
      setValues(draft.values)
      setIsAccrdToggle(draft.isAccrdToggle)
      setSubmittedIsAccrdToggle(draft.isAccrdToggle)
      setCustCdNmDisplay(draft.custCdNmDisplay)
      setRprsCustCdNmDisplay(draft.rprsCustCdNmDisplay)
      setEmpUserIdNmDisplay(draft.empUserIdNmDisplay)
    }
    isDraftReadyRef.current = true
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    const fetchSalesOffices = async () => {
      try {
        const response = await customerService.getSalesOffices()
        const offices = response.data
        const options = offices.map(office => ({
          label: office.deptNm,
          value: office.deptCd,
        }))

        options.sort((a, b) => a.label.localeCompare(b.label)) // ABC, ㄱㄴㄷ 순 정렬

        setSalesOfficeOptions([{ label: '전체', value: '' }, ...options])
      } catch (error) {
        console.error('Failed to fetch sales offices:', error)
        setSalesOfficeOptions([{ label: '전체', value: '' }])
      }
    }

    fetchSalesOffices()
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return

    saveDraft({
      values,
      searchParam,
      isAccrdToggle,
      custCdNmDisplay,
      rprsCustCdNmDisplay,
      empUserIdNmDisplay,
    })
  }, [
    custCdNmDisplay,
    empUserIdNmDisplay,
    isAccrdToggle,
    rprsCustCdNmDisplay,
    saveDraft,
    searchParam,
    values,
  ])

  const visibleSearchParam = useMemo(
    () => (submittedIsAccrdToggle ? searchParam : omitAdvancedSearchValues(searchParam)),
    [submittedIsAccrdToggle, searchParam]
  )

  const handleToggleAccrd = useCallback((nextValue?: boolean) => {
    setIsAccrdToggle(prev =>
      typeof nextValue === 'boolean' ? nextValue : !prev
    )
  }, [])

  const handleRowClick = (e: { data: any }) => {
    const customerData = e.data as CustListResponse
    navigate(`/customer/CustomerDetail/${customerData.custMstId}`)
  }

  const handleAddClick = () => {
    navigate(`/customer/CustomerDetail`)
  }

  const handleExcelDownload = useCallback(async () => {
    const response = await customerService.getCustExcel(visibleSearchParam)
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `고객사정보_${dayjs().format('YYYYMMDDHHmm')}.xlsx` // 파일 이름 설정
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [visibleSearchParam])
  const custCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        // 자동완성 값 1개 선택
        setCustCdNmDisplay(
          `${e.selectedItem.custCd} - ${e.selectedItem.custNm}`
        )
        handleChange({
          target: { name: 'custCdNm', value: e.selectedItem.custNm }, // For CustSearchParam
        })
        handleChange({
          target: { name: 'custCd', value: e.selectedItem.custCd }, // For CustSearchParam
        })
      } else {
        // 자동완성 미선택 유저 타입 키워드 검색
        setCustCdNmDisplay(e.value)
        handleChange({
          target: { name: 'custCdNm', value: e.value }, // For CustSearchParam
        })
        handleChange({
          target: { name: 'custCd', value: '' }, // For CustSearchParam
        })
      }
    },
    [handleChange, setCustCdNmDisplay]
  )
  // 대표코드/명
  const rprsCustCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        // 자동완성 값 1개 선택
        setRprsCustCdNmDisplay(
          `${e.selectedItem.rprsCustCd} - ${e.selectedItem.rprsCustNm}`
        )
        handleChange({
          target: { name: 'rprsCustCdNm', value: e.selectedItem.rprsCustNm }, // For CustSearchParam
        })
        handleChange({
          target: { name: 'rprsCustCd', value: e.selectedItem.rprsCustCd }, // For CustSearchParam
        })
      } else {
        // 자동완성 미선택 유저 타입 키워드 검색
        setRprsCustCdNmDisplay(e.value)
        handleChange({
          target: { name: 'rprsCustCdNm', value: e.value }, // For CustSearchParam
        })
        handleChange({
          target: { name: 'rprsCustCd', value: '' }, // For CustSearchParam
        })
      }
    },
    [handleChange, setRprsCustCdNmDisplay]
  )
  const empUserIdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        // 자동완성 값 1개 선택
        setEmpUserIdNmDisplay(
          `${e.selectedItem.empUserId} - ${e.selectedItem.empUserNm}`
        )
        handleChange({
          target: { name: 'empUserIdNm', value: '' },
        })
        // empUserId 값만 searchParam에 가져감
        handleChange({
          target: {
            name: 'empUserId',
            value: e.selectedItem.empUserId,
          }, // For CustSearchParam
        })
      } else {
        // 자동완성 미선택 시, 입력된 키워드는 화면에 표시하되, empUserId는 초기화
        setEmpUserIdNmDisplay(e.value) // Display the typed keyword
        handleChange({
          target: { name: 'empUserIdNm', value: e.value }, // For CustSearchParam like 검색
        })
        handleChange({
          target: { name: 'empUserId', value: '' },
        })
      }
    },
    [handleChange, setEmpUserIdNmDisplay]
  )

  const topBtns: FormBtn[] = useMemo(
    () => [
      { key: 'add', action: handleAddClick, txt: '신규등록', authorities: ['AU_CSM'] },
      { key: 'excel', action: handleExcelDownload, txt: '엑셀 다운로드', authorities: ['AU_CUS'] },
    ],
    [handleAddClick, handleExcelDownload]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: 'NO',
        style: { width: '40px' },
        body: cstmClmnRowIndex,
      },
      {
        header: '고객코드',
        field: 'custCd',
        style: { width: '100px' },
      },
      {
        header: '고객명',
        field: 'custNm',
      },
      {
        header: '영업소',
        field: 'bzoffiCd',
        style: { width: '100px' },
        body: (rowData: CustListResponse) => rowData.deptNm,
      },
      {
        header: '고객구분',
        field: 'custDivCd',
        style: { width: '100px' },
        body: (rowData: CustListResponse) => rowData.custDivCd,
      },
      {
        header: '고객유형',
        field: 'custTypeCd',
        style: { width: '100px' },
        body: (rowData: CustListResponse) => rowData.custTypeCd,
      },
      {
        header: '대표고객',
        field: 'rprsCustNm',
      },
      {
        header: '사업자번호',
        field: 'bizrno',
        style: { width: '120px' },
        body: (rowData: CustListResponse) => {
          const bizrno = rowData.bizrno
          if (!bizrno) return ''
          const cleaned = bizrno.replace(/[^\d]/g, '')
          if (cleaned.length === 10) {
            return `${cleaned.substring(0, 3)}-${cleaned.substring(3, 5)}-${cleaned.substring(5, 10)}`
          }
          return bizrno
        },
      },
      {
        header: '요양기관번호',
        field: 'careInstNo',
        style: { width: '120px' },
      },
      {
        header: 'ERP코드',
        field: 'sapCustCd',
        style: { width: '100px' },
      },
      {
        header: '담당사원',
        field: 'salsPicInfo',
      },
      {
        header: '고객상태',
        field: 'custStatCd',
        style: { width: '100px' },
        body: (rowData: CustListResponse) => rowData.custStatCd,
      },
      {
        header: '등록일시',
        field: 'createDtime',
        style: { width: '150px' },
        body: (rowData: CustListResponse) => rowData.createDtime,
      },
    ],
    []
  )

  return {
    pageTitle,
    dtColumns,
    values,
    custStatusOptions,
    custDivOptions,
    custHospTypeOptions,
    mediSubjTypeOptions,
    renewMonthOptions,
    custTypeOptions,
    YnOptions,
    salesOfficeOptions,
    searchParam: visibleSearchParam,
    isAccrdToggle,
    topBtns,
    customerService,
    setIsAccrdToggle: handleToggleAccrd,
    handleChange,
    handleInitializeSearch,
    submitForm,
    handleRowClick,
    custCdNmAutoCompleteHandleChange,
    rprsCustCdNmAutoCompleteHandleChange,
    empUserIdNmAutoCompleteHandleChange,
    custCdNmDisplay,
    rprsCustCdNmDisplay,
    empUserIdNmDisplay,
  }
}
