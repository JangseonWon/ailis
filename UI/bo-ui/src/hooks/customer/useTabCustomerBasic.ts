// ID - CUST_BASE_INFO_REG (Logic)
import { CustResponse } from '@/core/dto/customer/customer.dto'
import customerService from '@/core/services/customer/customer.service'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useFormik } from 'formik'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'

interface UseTabCustomerBasicProps {
  customerData: CustResponse | null
  setTabActive: React.Dispatch<any>
}

const initialFormValues: CustResponse = {
  custMstId: '',
  custCd: '',
  custNm: '',
  rstOutputCustNm: '',
  rprsNm: '',
  rprsCustYn: false,
  rprsCustCd: '',
  custDivCd: '',
  directAcctCd: '',
  directAcctAcctCd: '',
  frgnAcctYn: false,
  studyProjCustYn: false,
  studyProjNm: '',
  natnCd: '',
  useLangCd: '',
  crcyCd: '',
  custStatCd: '',
  reqPossYn: false,
  custTypeCd: '',
  custGradeCd: '',
  branchCd: '',
  bzoffiCd: '',
  bzoffiPicId: '',
  asrtCd: '',
  zipcd: '',
  addr1: '',
  addr2: '',
  hpUrl: '',
  careInstNo: '',
  careInstId: '',
  bizrno: '',
  corpNo: '',
  bzse: '',
  bztp: '',
  biznm: '',
  bizregRprsNm: '',
  openDt: '',
  billPublYn: false,
  billAutoPublTargetYn: false,
  addtaxInclYn: false,
  taxDivCd: '',
  billPic: '',
  billPicEmaiAddr: '',
  billPicTelno: '',
  billPublDt: 0,
  rprsAcctBillCombPublYn: false,
  payRtday: 0,
  payPlanDt: 0,
  payMethodCd: '',
  gccStmtMethodCd: '',
  sapCustCd: '',
  spcmPickupMethodCd: '',
  gcgPickupPicEmpNo: '',
  truncUnitCd: '',
  invcEmailRecpYn: false,
  invcRecpEmailAddr: '',
  outamtWritingYn: false,
  sotOutputYn: false,
  sotOutputQnty: 0,
  rstNtcnRecpYn: false,
  rstNtcnRecpEmailAddr: '',
  creator: '',
  createDtime: '',
  updater: '',
  updateDtime: '',
}

export const useTabCustomerBasic = ({
  customerData,
  setTabActive,
}: UseTabCustomerBasicProps) => {
  const navigate = useNavigate()
  const [isCodeDuplicate, setIsCodeDuplicate] = useState<boolean | null>(null)

  const { systemCodes, getSystemCodeName, useCodeOptions } = useSystemCode([
    'CSST',
    'CSTP',
    'ASRT',
    'CSDV',
    'PMMT',
    'CSMT',
    'SPUM',
    'UN',
    'CRCY',
    'LG',
  ])

  const csstOptions = useCodeOptions('CSST') // 고객상태
  const csdvOptions = useCodeOptions('CSDV') // 고객구분
  const asrtOptions = useCodeOptions('ASRT') // 종별등급
  const cstpOptions = useCodeOptions('CSTP') // 고객유형
  const pmmtOptions = useCodeOptions('PMMT') // 결제수단
  const csmtOptions = useCodeOptions('CSMT') // Cell 정산방식
  const spumOptions = useCodeOptions('SPUM') // 검체수거주체
  const unOptions = useCodeOptions('UN') // 국가
  const crcyOptions = useCodeOptions('CRCY') // 통화
  const lgOptions = useCodeOptions('LG') // 언어

  const [salesOfficeOptions, setSalesOfficeOptions] = useState<
    { label: string; value: string }[]
  >([])

  const [salesRepOptions, setSalesRepOptions] = useState<
    { label: string; value: string }[]
  >([])

  useEffect(() => {
    const fetchSalesOffices = async () => {
      try {
        const response = await customerService.getSalesOffices()
        const offices = response.data
        const options = offices.map(office => ({
          label: office.deptNm,
          value: office.deptCd,
        }))
        options.sort((a, b) => a.label.localeCompare(b.label))
        setSalesOfficeOptions([{ label: '선택', value: '' }, ...options])
      } catch (error) {
        console.error('Failed to fetch sales offices:', error)
        setSalesOfficeOptions([{ label: '선택', value: '' }])
      }
    }

    const fetchSalesReps = async () => {
      try {
        const response = await customerService.getUsersByDepartment(
          '90000000', // 영업소 2뎁스
          undefined
        )
        const users = response.data.content
        const options = users.map((user: any) => ({
          // Assuming user has userId and userNm
          label: user.userNm,
          value: user.userId,
        }))
        options.sort((a: { label: string }, b: { label: any }) =>
          a.label.localeCompare(b.label)
        )
        setSalesRepOptions([{ label: '선택', value: '' }, ...options])
      } catch (error) {
        console.error('Failed to fetch sales representatives:', error)
        setSalesRepOptions([{ label: '선택', value: '' }])
      }
    }

    fetchSalesOffices()
    fetchSalesReps()
  }, [])

  const custStatusOptions = useMemo(() => {
    return [...csstOptions]
  }, [csstOptions])

  const custDivOptions = useMemo(() => {
    return csdvOptions.map(option => ({
      val: option.value,
      txt: option.label,
    }))
  }, [csdvOptions])

  const custTypeOptions = useMemo(() => {
    return [...cstpOptions]
  }, [cstpOptions])

  const custHospTypeOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...asrtOptions]
  }, [asrtOptions])

  const payMethodOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...pmmtOptions]
  }, [pmmtOptions])

  const cellChargeTypeOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...csmtOptions]
  }, [csmtOptions])

  const sampleCollectorOptions = useMemo(() => {
    return spumOptions.map(option => ({
      val: option.value,
      txt: option.label,
    }))
  }, [spumOptions])

  const countryOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...unOptions]
  }, [unOptions])

  const currencyOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...crcyOptions]
  }, [crcyOptions])

  const languageOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...lgOptions]
  }, [lgOptions])

  const dayOptions = useMemo(() => {
    const options = [{ label: '선택', value: 0 }]
    for (let i = 1; i <= 31; i++) {
      options.push({ label: `${i}일`, value: i })
    }
    return options
  }, [])

  // 수정 모드 여부 (customerData가 있으면 수정 모드)
  const isEditMode = !!customerData?.custMstId

  // Formik 설정
  const formik = useFormik<CustResponse>({
    initialValues: useMemo(() => {
      const baseValues = customerData
        ? {
            ...initialFormValues,
            ...customerData,
            openDt: customerData.openDt || '',
            createDtime: customerData.createDtime || '',
            updateDtime: customerData.updateDtime || '',
            bzoffiCd: customerData.bzoffiCd || '',
          }
        : initialFormValues

      if (!baseValues.custTypeCd && custTypeOptions.length > 0) {
        baseValues.custTypeCd = custTypeOptions[0].value
      }
      return baseValues
    }, [customerData, custTypeOptions]),
    enableReinitialize: true,
    onSubmit: values => {
      console.log('Save Clicked', values)
      // TODO: 저장 API 호출
      const submitValues = {
        ...values,
      }
      if (isEditMode) {
        // update customer
      } else {
        // create customer
      }
      setTabActive(true) // 임시로 다음 탭으로 이동
    },
  })

  // 중복 확인 핸들러
  const handleDuplicateCheck = useCallback(() => {
    // TODO: API 연동
    if (formik.values.custCd === 'DUPLICATE_CODE') {
      setIsCodeDuplicate(true)
    } else {
      setIsCodeDuplicate(false)
    }
  }, [formik.values.custCd])

  // 저장 핸들러
  const handleSave = useCallback(() => {
    formik.handleSubmit()
  }, [formik])

  // 취소 핸들러
  const handleCancel = useCallback(() => navigate(`/Customer`), [navigate])

  const reqPossYnOptions = [
    { val: true, txt: '의뢰가능' },
    { val: false, txt: '의뢰불가능' },
  ]

  const rprsCustYnOptions = [
    { val: true, txt: '대표거래처' },
    { val: false, txt: '대표거래처아님' },
  ]

  const studyProjCustYnOptions = [
    { val: true, txt: '연구과제' },
    { val: false, txt: '연구과제아님' },
  ]

  const addtaxInclYnOptions = [
    { val: true, txt: '포함' },
    { val: false, txt: '포함하지않음' },
  ]

  const outamtWritingYnOptions = [
    { val: true, txt: '표기' },
    { val: false, txt: '미표기' },
  ]

  const frgnAcctYnOptions = [
    { val: false, txt: '국내거래처' },
    { val: true, txt: '해외거래처' },
  ]

  const billPublYnOptions = [
    { val: true, txt: '대상' },
    { val: false, txt: '대상아님' },
  ]

  const rprsAcctBillCombPublYnOptions = [
    { val: false, txt: '개별발행' },
    { val: true, txt: '통합발행' },
  ]

  return {
    isCodeDuplicate,
    isEditMode,
    handleDuplicateCheck,
    handleSave,
    handleCancel,
    formik,
    custDivOptions,
    custTypeOptions,
    custStatusOptions,
    custHospTypeOptions,
    reqPossYnOptions,
    rprsCustYnOptions,
    studyProjCustYnOptions,
    addtaxInclYnOptions,
    outamtWritingYnOptions,
    frgnAcctYnOptions,
    billPublYnOptions,
    rprsAcctBillCombPublYnOptions,
    salesOfficeOptions,
    salesRepOptions,
    payMethodOptions,
    cellChargeTypeOptions,
    sampleCollectorOptions,
    countryOptions,
    currencyOptions,
    languageOptions,
    dayOptions,
  }
}
