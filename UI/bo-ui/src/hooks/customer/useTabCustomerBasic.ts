// ID - CUST_BASE_INFO_REG (Logic)
import { CustResponse } from '@/core/dto/customer/customer.dto'
import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { BzValResponse } from '@/core/dto/system/businessCode.dto'
import customerService from '@/core/services/customer/customer.service'
import businessCodeService from '@/core/services/system/businessCode.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { getMessages } from '@utils/shared/common.utils'
import { useFormik } from 'formik'
import { isEqual } from 'lodash'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'

interface UseTabCustomerBasicProps {
  customerData: CustResponse | null
  setTabActive: React.Dispatch<any>
  onUpdateSuccess?: () => void
}

const initialFormValues: CustResponse = {
  // 기본정보
  custMstId: '',
  custCd: '',
  custNm: '',
  custDivCd: '',
  directAcctCd: '',
  directAcctNm: '',
  directAcctAcctCd: '',
  rprsNm: '',
  rstOutputCustNm: '',
  careInstId: '',
  custTypeCd: '',
  bzoffiCd: '',
  bzoffiPicId: '',
  custStatCd: '',
  rprsCustYn: true, // 대표거래처여부 default true
  rprsCustCd: '',
  rprsCustNm: '',
  studyProjCustYn: false, // 연구과제여부 default false
  studyProjNm: '',
  asrtCd: '',
  careInstNo: '',
  telNo: '',
  faxNo: '',
  zipcd: '',
  addr1: '',
  addr2: '',
  reqDivCd: '',
  reqPossTstLimitYn: false,
  // 사업자등록정보
  bizrno: '',
  sapCustCd: '',
  corpNo: '',
  bzse: '',
  bztp: '',
  biznm: '',
  bizregRprsNm: '',
  openDt: '',
  // 수금/정산/계산서정보
  billPublYn: true, // 계산서발행대상여부 default true
  addtaxInclYn: true, // 부가세포함여부 default true
  billPic: '',
  billPicEmaiAddr: '',
  billPicTelno: '',
  billPublDt: 31, // 계산서발행일자 default 31일
  payRtday: 30, // 결제회전일 default 30일
  payPlanDt: 10, // 결제예정일 default 10일
  payMethodCd: '',
  billAutoPublTargetYn: false,
  gccStmtMethodCd: '',
  spcmPickupMethodCd: '',
  gcgPickupPicEmpNo: '',
  outamtWritingYn: false,
  // 해외거래처정보
  frgnAcctYn: false,
  natnCd: '',
  useLangCd: '',
  crcyCd: '',
  // 기타
  custGradeCd: '',
  branchCd: '',
  hpUrl: '',
  taxDivCd: '',
  rprsAcctBillCombPublYn: false,
  truncUnitCd: '',
  invcEmailRecpYn: false,
  invcRecpEmailAddr: '',
  sotOutputYn: false,
  sotOutputQnty: 0,
  rstNtcnRecpYn: false,
  rstNtcnRecpEmailAddr: '',
  reqMethodCd: '',
  reqIfTypeCd: '',
  updateReason: '',
  // 테이블공통
  creator: '',
  createDtime: '',
  updater: '',
  updateDtime: '',
}

// 심평원 주소 데이터  주소 나누기
const parseHospitalAddress = (
  addr: string | null | undefined
): { addr1: string; addr2: string } => {
  if (!addr || addr.trim() === '') {
    return { addr1: '', addr2: '' }
  }

  const commaIndex = addr.indexOf(',')

  if (commaIndex === -1) {
    // 콤마 없으면 addr1 만
    return { addr1: addr.trim(), addr2: '' }
  }

  // 첫 번째 콤마로 나누기
  const addr1 = addr.substring(0, commaIndex).trim()
  const addr2 = addr.substring(commaIndex + 1).trim()

  return { addr1, addr2 }
}

const getPageContent = (data: any): any[] => {
  if (Array.isArray(data)) return data
  return data?.content ?? []
}

const omitDisplayOnlyFields = (data: any): any => {
  const { directAcctNm, rprsCustNm, careInstNm, ...payload } = data
  return payload
}

export const useTabCustomerBasic = ({
  customerData,
  setTabActive,
  onUpdateSuccess,
}: UseTabCustomerBasicProps) => {
  const navigate = useNavigate()

  const [isCodeDuplicate, setIsCodeDuplicate] = useState<boolean | null>(null)
  const [directAcctCdNmDisplay, setDirectAcctCdNmDisplay] = useState<string>('')
  const [rprsCustCdNmDisplay, setRprsCustCdNmDisplay] = useState<string>('')
  const [sapDummyCache, setSapDummyCache] = useState<BzValResponse[]>([])

  const initialValuesRef = useRef<CustResponse | null>(null)
  const isInitialBzoffiCdLoad = useRef<boolean>(true)
  const prevCustDivCdRef = useRef<string | undefined>(undefined)
  const frgnAcctYnRef = useRef(false)
  const frgnValuesBackupRef = useRef<{
    natnCd: string
    crcyCd: string
  } | null>(null)

  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const {
    systemCodes,
    getSystemCodeName,
    useCodeOptions,
    getDefaultValue,
    isLoading: isSystemCodesLoading,
    isLoaded: isSystemCodesLoaded,
  } = useSystemCode([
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
    'RQDV',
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
  const rqdvOptions = useCodeOptions('RQDV') // 의뢰구분코드

  const [salesOfficeOptions, setSalesOfficeOptions] = useState<
    { label: string; value: string; upDeptCd?: string }[]
  >([])

  const [salesRepOptions, setSalesRepOptions] = useState<
    { label: string; value: string }[]
  >([])

  const [gcgPickupRepOptions, setGcgPickupRepOptions] = useState<
    { label: string; value: string }[]
  >([])

  const [isFormInitialized, setIsFormInitialized] = useState(false)

  // 수정사유 다이얼로그
  const { openDialog } = useDialog(DialogType.CustomerUpdateReasonDlg)

  // customerData 변경 시 초기화 플래그 리셋
  useEffect(() => {
    if (initialValuesRef.current?.custMstId !== customerData?.custMstId) {
      // console.log('[DEBUG] Customer ID changed, resetting form state', {
      //   oldCustMstId: initialValuesRef.current?.custMstId,
      //   newCustMstId: customerData?.custMstId,
      // })
      setIsFormInitialized(false)
      initialValuesRef.current = null
      isInitialBzoffiCdLoad.current = true
      prevCustDivCdRef.current = undefined
    }
  }, [customerData?.custMstId])

  // 영업소 조회 API
  const { callApi: fetchSalesOffices } = useApi({
    api: customerService.getSalesOffices,
    onSuccess: data => {
      const options = data.map(office => ({
        label: office.deptNm,
        value: office.deptCd,
        upDeptCd: office.upDeptCd,
      }))
      options.sort((a, b) => a.label.localeCompare(b.label))
      setSalesOfficeOptions([{ label: '선택', value: '' }, ...options])
    },
    onError: error => {
      console.error('Failed to fetch sales offices:', error)
      openAlert('영업소', getMessages(error))
      setSalesOfficeOptions([{ label: '선택', value: '' }])
    },
  })

  // 영업담당자 조회 API
  const { callApi: fetchSalesReps } = useApi({
    api: (
      params: { deptCd: string; pageable?: any },
      headerParams?: HeaderParams
    ) =>
      customerService.getUsersByDepartment(
        params.deptCd,
        params.pageable,
        headerParams
      ),
    onSuccess: data => {
      const users = getPageContent(data)
      const options = users.map((user: any) => ({
        label: user.userNm,
        value: user.userId,
      }))
      options.sort((a: { label: string }, b: { label: any }) =>
        a.label.localeCompare(b.label)
      )
      setSalesRepOptions([{ label: '선택', value: '' }, ...options])
    },
    onError: error => {
      console.error('Failed to fetch sales representatives:', error)
      openAlert('영업소담당자', getMessages(error))
      setSalesRepOptions([{ label: '선택', value: '' }])
    },
  })

  // 수거담당자 조회 API
  const { callApi: fetchGcgPickupReps } = useApi({
    api: (
      params: { searchCondition: any; pageable?: any },
      headerParams?: HeaderParams
    ) =>
      customerService.getUserList(
        { ...params.searchCondition, ...params.pageable },
        headerParams
      ),
    onSuccess: data => {
      const users = getPageContent(data)
      const options = users.map((user: any) => ({
        label: `${user.userId} - ${user.userNm}`,
        value: user.userId,
      }))
      options.sort((a: { label: string }, b: { label: any }) =>
        a.label.localeCompare(b.label)
      )
      setGcgPickupRepOptions([{ label: '선택', value: '' }, ...options])
    },
    onError: error => {
      console.error('Failed to fetch gc genome pickup representatives:', error)
      openAlert('수거담당자', getMessages(error))
      setGcgPickupRepOptions([{ label: '선택', value: '' }])
    },
  })

  // 영업소와 검체수거주체 option 중 GC Genome 수거 클릭하면 나올 담당자 page mount 시 조회
  // 신규고객의 영업소담당자는 영업소 선택 시 조회
  // 기존고객은 현재 영업소 기준으로 선택해서 조회
  useEffect(() => {
    fetchSalesOffices({})
    fetchGcgPickupReps({
      searchCondition: { basicRoleCd: 'RO_PUP' },
      pageable: undefined,
    })
    prefetchSapDummy('SAPDUMMY')

    // 수정모드 일 때 영업소 값이 있으면 영업소담당자 조회
    if (customerData?.bzoffiCd) {
      fetchSalesReps({ deptCd: customerData.bzoffiCd, pageable: undefined })
    }
  }, [customerData?.custMstId])

  const custStatusOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...csstOptions]
  }, [csstOptions])

  const custDivOptions = useMemo(() => {
    return csdvOptions.map(option => ({
      val: option.value,
      txt: option.label,
    }))
  }, [csdvOptions])

  const custTypeOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...cstpOptions]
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

  const reqDivOptions = useMemo(() => {
    return [{ label: '선택', value: '' }, ...rqdvOptions]
  }, [rqdvOptions])

  const dayOptions = useMemo(() => {
    const options = [{ label: '선택', value: 0 }]
    for (let i = 1; i <= 31; i++) {
      options.push({ label: `${i}일`, value: i })
    }
    return options
  }, [])

  const payRtdayOptions = useMemo(() => {
    return [
      { label: '선택', value: 0 },
      { label: '30일', value: 30 },
      { label: '60일', value: 60 },
      { label: '90일', value: 90 },
      { label: '120일', value: 120 },
      { label: '150일', value: 150 },
      { label: '180일', value: 180 },
    ]
  }, [])

  // 수정 모드 여부 (customerData가 있으면 수정 모드)

  const isEditMode = !!customerData?.custMstId

  // 고객 수정 API
  const { callApi: updateCustomer } = useApi({
    api: (params: { custMstId: string; payload: any }) =>
      customerService.updateCust(params.custMstId, params.payload),
    onSuccess: () => {
      // console.log('Customer updated successfully')
      openAlert('고객 수정', '고객 정보가 성공적으로 수정되었습니다.')
      if (onUpdateSuccess) {
        onUpdateSuccess()
      }
    },
    onError: error => {
      console.error('Failed to update customer:', error)
      openAlert('고객 수정', getMessages(error))
    },
  })

  // 고객 등록 API
  const { callApi: registerCustomer } = useApi({
    api: (params: any) => customerService.registerCust(params),
    onSuccess: data => {
      openAlert('고객 등록', '고객 정보가 성공적으로 등록되었습니다.')

      const newCustMstId = data?.custMstId
      if (newCustMstId) {
        navigate(`/customer/CustomerDetail/${newCustMstId}`)
      } else {
        navigate('/customer/Customer')
      }
    },
    onError: error => {
      console.error('Failed to register customer:', error)
      openAlert('에러', getMessages(error))
    },
  })

  // null을 빈 문자열로 변환하는 함수 (백엔드 → 프론트엔드)
  const convertNullsToEmptyStrings = (obj: any): any => {
    const result: any = {}
    Object.keys(obj).forEach(key => {
      const value = obj[key]

      // null을 빈 문자열로 변환 (React input은 null을 받을 수 없음)
      if (value === null) {
        result[key] = ''
      }
      // undefined도 빈 문자열로 변환
      else if (value === undefined) {
        result[key] = ''
      }
      // 나머지는 그대로
      else {
        result[key] = value
      }
    })
    return result
  }

  // 빈 문자열을 null로 변환하는 함수 (프론트엔드 → 백엔드)
  const convertEmptyStringsToNull = (obj: any): any => {
    // nullable 정수 필드 목록 (0을 null로 변환해야 하는 필드 - 날짜 선택 필드)
    const nullableIntegerFields = [
      'billPublDt', // 계산서발행일자 (1-31일, 0은 미선택) default 31일
      'payRtday', // 결제회전일 (30일,60일,90일,120일,150일,180일, 0은 미선택) default 30일
      'payPlanDt', // 결제예정일 (1-31일, 0은 미선택) default 10일
    ]

    // 필수(non-nullable) string 필드 목록 - 빈 문자열을 null로 변환하면 안 됨
    const requiredStringFields = [
      'custCd',
      'custNm',
      'custDivCd',
      'custTypeCd',
      'custStatCd',
      'reqDivCd',
      'gccStmtMethodCd',
      'natnCd',
      'useLangCd',
      'crcyCd',
      'taxDivCd',
    ]

    const result: any = {}
    Object.keys(obj).forEach(key => {
      const value = obj[key]

      // 필수 string 필드는 빈 문자열 그대로 유지 (null 변환 안 함)
      if (value === '' && requiredStringFields.includes(key)) {
        result[key] = value
      }
      // 빈 문자열을 null로 변환 (필수 필드 제외)
      else if (value === '') {
        result[key] = null
      }
      // nullable 정수 필드의 0을 null로 변환
      else if (
        typeof value === 'number' &&
        value === 0 &&
        nullableIntegerFields.includes(key)
      ) {
        result[key] = null
      }
      // 숫자 필드는 그대로 유지 (0 포함)
      else if (typeof value === 'number') {
        result[key] = value
      }
      // 불린 값은 그대로 유지
      else if (typeof value === 'boolean') {
        result[key] = value
      }
      // 나머지는 그대로
      else {
        result[key] = value
      }
    })
    return result
  }

  // Formik 설정
  const formik = useFormik<CustResponse>({
    initialValues: useMemo(() => {
      if (!customerData) {
        return initialFormValues
      }

      // 백엔드에서 받은 데이터의 null 값을 빈 문자열로 변환
      const normalizedData = convertNullsToEmptyStrings(customerData)

      return {
        ...initialFormValues,
        ...normalizedData,
        openDt: normalizedData.openDt || '',
        createDtime: normalizedData.createDtime || '',
        updateDtime: normalizedData.updateDtime || '',
        bzoffiCd: normalizedData.bzoffiCd || '',
      }
    }, [customerData]),
    enableReinitialize: true,
    onSubmit: async values => {
      // 신규 등록 시 중복확인 필수
      if (!isEditMode) {
        if (isCodeDuplicate === null) {
          openAlert('고객코드', '고객코드 중복확인을 해주세요.')
          return
        }
        if (isCodeDuplicate === true) {
          openAlert(
            '고객코드',
            '사용중인 고객코드입니다. 다른 코드를 사용해주세요.'
          )
          return
        }
      }

      if (isEditMode) {
        // update customer
        if (!values.custMstId) {
          console.error('Update failed: custMstId is missing.')
          openAlert('고객코드', '고객 ID가 없습니다.')
          return
        }
        const {
          custMstId,
          creator,
          createDtime,
          updater,
          updateDtime,
          ...updatePayload
        } = values

        // 직접거래처의 경우 custCd를 넣어줌
        if (updatePayload.custDivCd === 'CSDV_DA') {
          // 직접거래처: Use custCd if directAcctCd is empty/null
          if (
            !updatePayload.directAcctCd ||
            updatePayload.directAcctCd.trim() === ''
          ) {
            updatePayload.directAcctCd = updatePayload.custCd
            updatePayload.directAcctNm = updatePayload.custNm
          }
          // 직접거래처 + 대표거래처: rprsCustCd = custCd
          if (updatePayload.rprsCustYn === true) {
            updatePayload.rprsCustCd = updatePayload.custCd
          }
        } else if (updatePayload.custDivCd === 'CSDV_RA') {
          // 재수탁거래처: rprsCustYn 부속거래처 고정, rprsCustCd = directAcctCd
          updatePayload.rprsCustYn = false
          updatePayload.rprsCustCd = updatePayload.directAcctCd
        }

        // 빈 문자열을 null로 변환
        const cleanedPayload = convertEmptyStringsToNull(
          omitDisplayOnlyFields(updatePayload)
        )
        await updateCustomer({ custMstId, payload: cleanedPayload })
      } else {
        // create customer
        const {
          custMstId,
          creator,
          createDtime,
          updater,
          updateDtime,
          ...command
        } = values

        // 직접거래처의 경우 custCd를 넣어줌
        if (command.custDivCd === 'CSDV_DA') {
          // 직접거래처: Use custCd if directAcctCd is empty/null
          if (!command.directAcctCd || command.directAcctCd.trim() === '') {
            command.directAcctCd = command.custCd
            command.directAcctNm = command.custNm
          }
          // 직접거래처 + 대표거래처: rprsCustCd = custCd
          if (command.rprsCustYn === true) {
            command.rprsCustCd = command.custCd
          }
        } else if (command.custDivCd === 'CSDV_RA') {
          // 재수탁거래처: rprsCustYn 부속거래처 고정, rprsCustCd = directAcctCd
          command.rprsCustYn = false
          command.rprsCustCd = command.directAcctCd
        }

        // 빈 문자열을 null로 변환
        const cleanedCommand = convertEmptyStringsToNull(
          omitDisplayOnlyFields(command)
        )
        await registerCustomer(cleanedCommand)
      }
    },
  })

  useEffect(() => {
    frgnAcctYnRef.current = formik.values.frgnAcctYn
  }, [formik.values.frgnAcctYn])

  const applySapDummy = useCallback(
    (data: BzValResponse[]) => {
      const discriminator = frgnAcctYnRef.current ? '해외' : '국내'
      const matching = data.find(row => row.itemVal03 === discriminator)
      if (matching) {
        formik.setFieldValue('bizrno', matching.itemVal01 || '')
        formik.setFieldValue('sapCustCd', matching.itemVal02 || '')
      }
    },
    [formik]
  )

  // 페이지 로드 시 SAPDUMMY 프리페치
  const { callApi: prefetchSapDummy } = useApi({
    api: businessCodeService.getBzValByCateCd,
    onSuccess: (data: BzValResponse[]) => setSapDummyCache(data),
    onError: () => {},
  })

  // 액션 시점 직접 조회 (캐시 미존재 fallback)
  const { callApi: fetchSapDummy } = useApi({
    api: businessCodeService.getBzValByCateCd,
    onSuccess: applySapDummy,
    onError: () => {},
  })

  // default 값 설정
  useEffect(() => {
    if (!isEditMode && !formik.values.custTypeCd && cstpOptions.length > 0) {
      const defaultValue = getDefaultValue('CSTP')
      if (defaultValue) {
        formik.setFieldValue('custTypeCd', defaultValue)
      }
    }
  }, [isEditMode, cstpOptions, formik.values.custTypeCd])

  useEffect(() => {
    if (!isEditMode && !formik.values.custDivCd && csdvOptions.length > 0) {
      const defaultValue = getDefaultValue('CSDV')
      if (defaultValue) {
        formik.setFieldValue('custDivCd', defaultValue)
      }
    }
  }, [isEditMode, csdvOptions, formik.values.custDivCd])

  useEffect(() => {
    if (formik.values.directAcctCd && formik.values.directAcctNm) {
      setDirectAcctCdNmDisplay(`${formik.values.directAcctNm}`)
    } else {
      setDirectAcctCdNmDisplay('')
    }
    // 재수탁거래처: directAcctCd 변경 시 rprsCustCd 동기화
    if (formik.values.custDivCd === 'CSDV_RA') {
      formik.setFieldValue('rprsCustCd', formik.values.directAcctCd ?? '')
      formik.setFieldValue('rprsCustNm', formik.values.directAcctNm ?? '')
    }
  }, [formik.values.directAcctCd, formik.values.directAcctNm])

  useEffect(() => {
    if (formik.values.rprsCustCd && formik.values.rprsCustNm) {
      setRprsCustCdNmDisplay(`${formik.values.rprsCustNm}`)
    } else {
      setRprsCustCdNmDisplay('')
    }
  }, [formik.values.rprsCustCd, formik.values.rprsCustNm])

  // rprsCustYn이 true로 변경되면 rprsCustCd, rprsCustNm 초기화 + 계산서통합발행여부 개별발행으로 리셋
  useEffect(() => {
    if (formik.values.rprsCustYn === true) {
      formik.setFieldValue('rprsCustCd', '')
      formik.setFieldValue('rprsCustNm', '')
      setRprsCustCdNmDisplay('')
      formik.setFieldValue('rprsAcctBillCombPublYn', false)
    }
  }, [formik.values.rprsCustYn])

  // 영업소 변경되면 영업소담당자 조회
  useEffect(() => {
    const bzoffiCd = formik.values.bzoffiCd

    // 초기 로드 시 스킵 (수정모드에서 기존 영업소담당자 보존)
    if (isInitialBzoffiCdLoad.current) {
      isInitialBzoffiCdLoad.current = false
      return
    }

    // 수정, 영업소 선택되어있을 때
    if (bzoffiCd && bzoffiCd.trim() !== '') {
      fetchSalesReps({ deptCd: bzoffiCd, pageable: undefined })
    } else {
      // 신규
      setSalesRepOptions([{ label: '선택', value: '' }])
    }

    // 영업소 변경되면 영업소담당자 클리어
    if (formik.values.bzoffiPicId) {
      formik.setFieldValue('bzoffiPicId', '')
    }
  }, [formik.values.bzoffiCd])

  // 영업소 변경되면 브랜치코드(지사코드) 자동 설정
  useEffect(() => {
    const bzoffiCd = formik.values.bzoffiCd

    if (bzoffiCd && bzoffiCd.trim() !== '') {
      const selectedOffice = salesOfficeOptions.find(
        office => office.value === bzoffiCd
      )

      if (selectedOffice?.upDeptCd) {
        formik.setFieldValue('branchCd', selectedOffice.upDeptCd)
      }
    } else {
      // 영업소가 선택 해제되면 브랜치코드도 클리어
      formik.setFieldValue('branchCd', '')
    }
  }, [formik.values.bzoffiCd, salesOfficeOptions])

  // 검체수거주체 default (etc2 = 'DEFAULT')
  useEffect(() => {
    if (
      !isEditMode &&
      spumOptions.length > 0 &&
      !formik.values.spcmPickupMethodCd
    ) {
      const defaultValue = getDefaultValue('SPUM')
      if (defaultValue) {
        formik.setFieldValue('spcmPickupMethodCd', defaultValue)
      }
    }
  }, [isEditMode, spumOptions, formik.values.spcmPickupMethodCd])

  // 검체수거주체 GC Cell 로 바뀌면 수거담당자 gcgPickupPicEmpNo 초기화
  useEffect(() => {
    const defaultSpum = getDefaultValue('SPUM')
    if (defaultSpum && formik.values.spcmPickupMethodCd === defaultSpum) {
      formik.setFieldValue('gcgPickupPicEmpNo', '')
    }
  }, [formik.values.spcmPickupMethodCd])

  // billPublYn 사용자 클릭 핸들러 (useEffect 대신 명시적 핸들러로 side effect 제어)
  const handleBillPublYnChange = useCallback(
    (value: boolean) => {
      formik.setFieldValue('billPublYn', value)
      if (value === false) {
        formik.setFieldValue('billPic', '')
        formik.setFieldValue('billPicEmaiAddr', '')
        formik.setFieldValue('billPicTelno', '')
        formik.setFieldValue('billPublDt', 0)
        if (sapDummyCache.length > 0) {
          applySapDummy(sapDummyCache)
        } else {
          fetchSapDummy('SAPDUMMY')
        }
      } else {
        formik.setFieldValue('bizrno', '')
        formik.setFieldValue('sapCustCd', '')
        formik.setFieldValue('billPublDt', 31)
      }
    },
    [formik, sapDummyCache, applySapDummy, fetchSapDummy]
  )

  // frgnAcctYn 사용자 클릭 핸들러
  const handleFrgnAcctYnChange = useCallback(
    (value: boolean) => {
      formik.setFieldValue('frgnAcctYn', value)
      if (formik.values.billPublYn === false) {
        if (sapDummyCache.length > 0) {
          applySapDummy(sapDummyCache)
        } else {
          fetchSapDummy('SAPDUMMY')
        }
      }
    },
    [formik, sapDummyCache, applySapDummy, fetchSapDummy]
  )

  // 고객상태 default (etc2 = 'DEFAULT')
  useEffect(() => {
    if (!isEditMode && !formik.values.custStatCd && csstOptions.length > 0) {
      const defaultValue = getDefaultValue('CSST')
      if (defaultValue) {
        formik.setFieldValue('custStatCd', defaultValue)
      }
    }
  }, [isEditMode, csstOptions, formik.values.custStatCd])

  // 의뢰구분코드 default (etc2 = 'DEFAULT')
  useEffect(() => {
    if (!isEditMode && !formik.values.reqDivCd && rqdvOptions.length > 0) {
      const defaultValue = getDefaultValue('RQDV')
      if (defaultValue) {
        formik.setFieldValue('reqDivCd', defaultValue)
      }
    }
  }, [isEditMode, rqdvOptions, formik.values.reqDivCd])

  // 결제수단 default (etc2 = 'DEFAULT')
  useEffect(() => {
    if (!isEditMode && !formik.values.payMethodCd && pmmtOptions.length > 0) {
      const defaultValue = getDefaultValue('PMMT')
      if (defaultValue) {
        formik.setFieldValue('payMethodCd', defaultValue)
      }
    }
  }, [isEditMode, pmmtOptions, formik.values.payMethodCd])

  // Cell 정산방식 default (etc2 = 'DEFAULT')
  useEffect(() => {
    if (
      !isEditMode &&
      !formik.values.gccStmtMethodCd &&
      csmtOptions.length > 0
    ) {
      const defaultValue = getDefaultValue('CSMT')
      if (defaultValue) {
        formik.setFieldValue('gccStmtMethodCd', defaultValue)
      }
    }
  }, [isEditMode, csmtOptions, formik.values.gccStmtMethodCd])

  // 국가 default (etc2 = 'DEFAULT')
  useEffect(() => {
    if (!isEditMode && !formik.values.natnCd && unOptions.length > 0) {
      const defaultValue = getDefaultValue('UN')
      if (defaultValue) {
        formik.setFieldValue('natnCd', defaultValue)
      }
    }
  }, [isEditMode, unOptions, formik.values.natnCd])

  // 언어 default (etc2 = 'DEFAULT')
  useEffect(() => {
    if (!isEditMode && !formik.values.useLangCd && lgOptions.length > 0) {
      const defaultValue = getDefaultValue('LG')
      if (defaultValue) {
        formik.setFieldValue('useLangCd', defaultValue)
      }
    }
  }, [isEditMode, lgOptions, formik.values.useLangCd])

  // 통화 default (etc2 = 'DEFAULT')
  useEffect(() => {
    if (!isEditMode && !formik.values.crcyCd && crcyOptions.length > 0) {
      const defaultValue = getDefaultValue('CRCY')
      if (defaultValue) {
        formik.setFieldValue('crcyCd', defaultValue)
      }
    }
  }, [isEditMode, crcyOptions, formik.values.crcyCd])

  // 해외거래처 토글 시 국가/통화 백업 및 복원
  useEffect(() => {
    if (!formik.values.frgnAcctYn) {
      // 국내 전환: 현재 해외 값 백업 후 기본값으로 리셋
      if (formik.values.natnCd || formik.values.crcyCd) {
        frgnValuesBackupRef.current = {
          natnCd: formik.values.natnCd,
          crcyCd: formik.values.crcyCd,
        }
      }
      const defaultNatn = getDefaultValue('UN')
      const defaultLang = getDefaultValue('LG')
      const defaultCrcy = getDefaultValue('CRCY')
      if (defaultNatn) formik.setFieldValue('natnCd', defaultNatn)
      if (defaultLang) formik.setFieldValue('useLangCd', defaultLang)
      if (defaultCrcy) formik.setFieldValue('crcyCd', defaultCrcy)
    } else if (frgnValuesBackupRef.current) {
      // 해외 재전환: 백업값 복원
      formik.setFieldValue('natnCd', frgnValuesBackupRef.current.natnCd)
      formik.setFieldValue('crcyCd', frgnValuesBackupRef.current.crcyCd)
      frgnValuesBackupRef.current = null
    }
  }, [formik.values.frgnAcctYn])

  // Clear directAcctCd field display when custDivCd changes
  useEffect(() => {
    const custDivCd = formik.values.custDivCd
    if (!custDivCd) return

    if (prevCustDivCdRef.current === undefined) {
      prevCustDivCdRef.current = custDivCd
      return
    }

    if (prevCustDivCdRef.current === custDivCd) return
    prevCustDivCdRef.current = custDivCd

    if (custDivCd === 'CSDV_DA') {
      // 직접거래처: Clear the field (will be auto-filled with custCd on submit)
      formik.setFieldValue('directAcctCd', '')
      formik.setFieldValue('directAcctNm', '')
      setDirectAcctCdNmDisplay('')
    } else if (custDivCd === 'CSDV_RA') {
      // 재수탁거래처: Clear if it was previously auto-set
      if (
        formik.values.directAcctCd &&
        formik.values.directAcctCd === formik.values.custCd
      ) {
        formik.setFieldValue('directAcctCd', '')
        formik.setFieldValue('directAcctNm', '')
        setDirectAcctCdNmDisplay('')
      }
      // 재수탁거래처: 대표거래처여부 부속거래처 고정, rprsCustCd = directAcctCd
      formik.setFieldValue('rprsCustYn', false)
      formik.setFieldValue('rprsCustCd', formik.values.directAcctCd ?? '')
      formik.setFieldValue('rprsCustNm', formik.values.directAcctNm ?? '')
    }
  }, [formik.values.custDivCd])

  // 수정 모드에서 폼이 완전히 초기화된 후 초기값 캡처
  useEffect(() => {
    const hasSystemCodes =
      csstOptions.length > 0 && cstpOptions.length > 0 && csdvOptions.length > 0

    if (
      isEditMode &&
      !isFormInitialized &&
      formik.values.custMstId &&
      hasSystemCodes &&
      salesOfficeOptions.length > 0
    ) {
      // 모든 useEffect가 실행된 후 약간의 지연을 두고 초기값 캡처
      const timer = setTimeout(() => {
        // console.log('[DEBUG] Capturing initial values', {
        //   custMstId: formik.values.custMstId,
        //   hasRef: !!initialValuesRef.current,
        // })
        initialValuesRef.current = JSON.parse(JSON.stringify(formik.values))
        setIsFormInitialized(true)
      }, 100)
      return () => clearTimeout(timer)
    }
  }, [
    isEditMode,
    isFormInitialized,
    formik.values,
    csstOptions.length,
    cstpOptions.length,
    csdvOptions.length,
    salesOfficeOptions.length,
  ])

  // 고객코드 중복 확인 API

  const { callApi: checkDuplicateCustCd } = useApi({
    api: (params: string) => customerService.checkDuplicateCustCd(params),

    onSuccess: data => {
      setIsCodeDuplicate(data)
    },

    onError: error => {
      console.error('Failed to check duplicate customer code:', error)

      setIsCodeDuplicate(null)
    },
  })

  // 중복 확인 핸들러

  const handleDuplicateCheck = useCallback(async () => {
    if (!formik.values.custCd?.trim()) {
      openAlert('고객코드', '고객코드를 입력해주세요.')
      setIsCodeDuplicate(null)
      return
    }

    await checkDuplicateCustCd(formik.values.custCd)
  }, [formik, checkDuplicateCustCd, openAlert])

  // ERP 코드확인 API

  const { callApi: callCheckErpCustCd } = useApi({
    api: (params: { customers: { stcd1: string }[] }) =>
      customerService.checkErpCustCd(params),

    onSuccess: data => {
      const kunnr = (data as any)?.data?.[0]?.kunnr
      if (kunnr) {
        if (formik.values.sapCustCd && formik.values.sapCustCd !== kunnr) {
          openConfirm(
            'ERP 코드확인',
            `기존 ERP 코드(${formik.values.sapCustCd})가 있습니다. 새로운 코드(${kunnr})로 변경하시겠습니까?`,
            () => {
              formik.setFieldValue('sapCustCd', kunnr)
            }
          )
        } else {
          formik.setFieldValue('sapCustCd', kunnr)
        }
      } else if (formik.values.sapCustCd) {
        openConfirm(
          'ERP 코드확인',
          '사업자등록번호가 유효하지 않습니다. 이전 정보를 유지할까요?',
          () => {
            // 유지: 아무것도 하지 않음
          },
          () => {
            formik.setFieldValue('bizrno', '')
            formik.setFieldValue('sapCustCd', '')
          }
        )
      } else {
        openAlert('ERP 코드확인', '사업자 등록 번호를 다시 확인해 주세요.')
      }
    },

    onError: error => {
      openAlert('ERP 코드확인', getMessages(error))
    },
  })

  const handleErpCodeCheck = useCallback(async () => {
    const bizrno = formik.values.bizrno?.replace(/[^0-9]/g, '') ?? ''
    if (!bizrno) {
      openAlert('ERP 코드확인', '사업자등록번호를 입력해주세요.')
      return
    }
    await callCheckErpCustCd({ customers: [{ stcd1: bizrno }] })
  }, [formik, callCheckErpCustCd, openAlert])

  // 직접거래처명/거래처코드 자동완성 핸들러

  const directAcctCdNmAutoCompleteHandleChange = useCallback(
    (e: {
      value: string

      selectedItem?: { directAcctCd: string; directAcctNm: string }
    }) => {
      const { value, selectedItem } = e

      if (selectedItem) {
        formik.setFieldValue('directAcctCd', selectedItem.directAcctCd)

        formik.setFieldValue('directAcctNm', selectedItem.directAcctNm)

        setDirectAcctCdNmDisplay(selectedItem.directAcctNm)
      } else {
        formik.setFieldValue('directAcctCd', '')
        formik.setFieldValue('directAcctNm', '')
        setDirectAcctCdNmDisplay(value)
      }
    },

    [formik]
  )

  // 대표거래처명/대표코드 자동완성 핸들러

  const rprsCustCdNmAutoCompleteHandleChange = useCallback(
    (e: {
      value: string

      selectedItem?: { rprsCustCd: string; rprsCustNm: string }
    }) => {
      const { value, selectedItem } = e

      if (selectedItem) {
        formik.setFieldValue('rprsCustCd', selectedItem.rprsCustCd)

        formik.setFieldValue('rprsCustNm', selectedItem.rprsCustNm)

        setRprsCustCdNmDisplay(selectedItem.rprsCustNm)
      } else {
        formik.setFieldValue('rprsCustCd', '')
        formik.setFieldValue('rprsCustNm', '')
        setRprsCustCdNmDisplay(value)
      }
    },

    [formik]
  )

  // 심평원 선택시 자동입력 전 기존 데이터 확인 helper
  const hasExistingHospitalData = useCallback(
    (formValues: CustResponse): boolean => {
      const hasAsrtCd = !!(formValues.asrtCd && formValues.asrtCd.trim() !== '')
      const hasTelNo = !!(formValues.telNo && formValues.telNo.trim() !== '')
      const hasZipcd = !!(formValues.zipcd && formValues.zipcd.trim() !== '')
      const hasAddr1 = !!(formValues.addr1 && formValues.addr1.trim() !== '')
      const hasAddr2 = !!(formValues.addr2 && formValues.addr2.trim() !== '')

      return hasAsrtCd || hasTelNo || hasZipcd || hasAddr1 || hasAddr2
    },
    []
  )

  // 심평원 선택시 자동입력 helper
  const fillHospitalFields = useCallback(
    (hospital: {
      careInstId: string
      careInstNm: string
      asrtCd?: string | null
      zipcd?: string | null
      addr?: string | null
      telno?: string | null
    }) => {
      formik.setFieldValue('careInstId', hospital.careInstId)
      formik.setFieldValue('careInstNm', hospital.careInstNm)

      // Backend 리턴값 "01", "02", etc.,  "ASRT_01", "ASRT_02",
      if (hospital.asrtCd) {
        const matchingCode = asrtOptions.find(option =>
          option.value.endsWith(`_${hospital.asrtCd}`)
        )
        if (matchingCode) {
          formik.setFieldValue('asrtCd', matchingCode.value)
        }
      }

      if (hospital.telno) {
        formik.setFieldValue('telNo', hospital.telno)
      }

      if (hospital.zipcd) {
        formik.setFieldValue('zipcd', hospital.zipcd)
      }

      if (hospital.addr) {
        const { addr1, addr2 } = parseHospitalAddress(hospital.addr)
        formik.setFieldValue('addr1', addr1)
        formik.setFieldValue('addr2', addr2)
      }
    },
    [formik, asrtOptions]
  )

  const handleCareInstChange = useCallback(
    (
      selectedHospital: {
        careInstId: string
        careInstNm: string
        asrtCd?: string | null
        zipcd?: string | null
        addr?: string | null
        telno?: string | null
      } | null
    ) => {
      if (selectedHospital) {
        // Check if critical fields already have data
        if (hasExistingHospitalData(formik.values)) {
          // Show confirmation dialog before overwriting
          openConfirm(
            '병원 정보 업데이트 확인',
            '이미 등록된 정보가 있습니다. 심평원 정보로 다시 업데이트 하시겠습니까?',
            () => {
              // User confirmed: overwrite all fields
              fillHospitalFields(selectedHospital)
            },
            () => {
              // User declined: only set hospital ID and name
              formik.setFieldValue('careInstId', selectedHospital.careInstId)
              formik.setFieldValue('careInstNm', selectedHospital.careInstNm)
            }
          )
        } else {
          // No existing data: auto-fill all fields without confirmation
          fillHospitalFields(selectedHospital)
        }
      }
      // No else block - don't clear fields when hospital is deselected
    },
    [formik, hasExistingHospitalData, fillHospitalFields]
  )

  // 실제 저장 처리 함수
  const processSave = useCallback(
    async (updateReason?: string | null) => {
      // updateReason이 있으면 formik에 설정
      if (updateReason !== undefined && updateReason !== null) {
        formik.setFieldValue('updateReason', updateReason)
        // 약간의 지연 후 submit (formik state 업데이트 반영)
        setTimeout(() => {
          formik.handleSubmit()
        }, 50)
      } else {
        formik.handleSubmit()
      }
    },
    [formik]
  )

  // 저장 핸들러
  const handleSave = useCallback(async () => {
    // 필수값 검사
    const missingFields: string[] = []
    if (!formik.values.custCd?.trim()) missingFields.push('고객코드')
    if (!formik.values.custNm?.trim()) missingFields.push('고객명')
    if (!formik.values.bzoffiCd?.trim()) missingFields.push('영업소')
    if (formik.values.studyProjCustYn && !formik.values.studyProjNm?.trim())
      missingFields.push('연구과제명')
    if (
      formik.values.custDivCd === 'CSDV_RA' &&
      !formik.values.directAcctCd?.trim()
    )
      missingFields.push('직접거래처명/거래처코드')
    if (formik.values.rprsCustYn === false && !formik.values.rprsCustCd?.trim())
      missingFields.push('대표거래처명/거래처코드')
    if (formik.values.frgnAcctYn === true) {
      if (!formik.values.natnCd?.trim()) missingFields.push('국가')
      if (!formik.values.crcyCd?.trim()) missingFields.push('통화')
    }
    if (formik.values.billPublYn === true) {
      if (!formik.values.billPic?.trim())
        missingFields.push('고객계산서담당자명')
      if (!formik.values.billPicEmaiAddr?.trim())
        missingFields.push('계산서담당자이메일')
      if (!formik.values.billPicTelno?.trim())
        missingFields.push('계산서담당자연락처')
    }
    if (missingFields.length > 0) {
      openAlert(
        '고객 기본정보',
        `필수값을 입력 부탁드립니다.\n- ${missingFields.join('\n- ')}`
      )
      return
    }

    if (isEditMode) {
      // 폼이 완전히 초기화되지 않았으면 저장 불가
      // console.log('[DEBUG] handleSave - checking initial ref', {
      //   hasRef: !!initialValuesRef.current,
      //   isFormInitialized,
      //   custMstId: formik.values.custMstId,
      // })

      if (!initialValuesRef.current) {
        console.warn(
          '[WARN] initialValuesRef is null, proceeding without comparison'
        )
        processSave()
        return
      }

      // Function to normalize values for comparison
      const normalize = (obj: any) => {
        if (!obj) return {}
        const newObj = { ...obj }
        Object.keys(newObj).forEach(key => {
          const value = newObj[key]
          // Convert null/undefined to empty string
          if (value === null || value === undefined) {
            newObj[key] = ''
          }
          // Convert 0 to empty string for optional number fields (날짜 선택 필드)
          else if (
            value === 0 &&
            ['billPublDt', 'payRtday', 'payPlanDt'].includes(key)
          ) {
            newObj[key] = ''
          }
        })
        return newObj
      }

      // 필터링할 필드 목록 (비교에서 제외할 필드)
      const excludedFields = [
        'custMstId',
        'creator',
        'createDtime',
        'updater',
        'updateDtime',
        'updateReason', // 변경사유는 매번 새로 입력
        'directAcctNm', // 표시용 필드 (백엔드 전송 안함)
        'rprsCustNm', // 표시용 필드 (백엔드 전송 안함)
        'careInstNm', // 표시용 필드 (백엔드 전송 안함)
      ]

      const filterAndNormalize = (obj: any) => {
        const filtered = Object.fromEntries(
          Object.entries(obj || {}).filter(
            ([key]) => !excludedFields.includes(key)
          )
        )
        return normalize(filtered)
      }

      const initialNormalized = filterAndNormalize(initialValuesRef.current)
      const currentNormalized = filterAndNormalize(formik.values)

      const diff = Object.keys(currentNormalized).filter(
        key => !isEqual(initialNormalized[key], currentNormalized[key])
      )
      // console.log('[DEBUG] Comparison result', {
      //   isEqual: isEqual(initialNormalized, currentNormalized),
      //   diffFieldsCount: diff.length,
      //   diffFields: diff,
      // })

      if (isEqual(initialNormalized, currentNormalized)) {
        // console.log('[DEBUG] No changes detected')
        openAlert('고객 수정', '수정사항이 없습니다.')
        return
      }

      // console.log('[DEBUG] Changes detected, proceeding with save')
      // 수정사항이 있으면 수정사유 등록 여부 확인
      openConfirm(
        '고객정보 수정',
        '수정사유를 등록하시겠습니까?',
        () => {
          // 예: 수정사유 다이얼로그 열기
          openDialog({
            data: {
              onConfirm: (reason: string) => {
                processSave(reason)
              },
            },
          })
        },
        () => {
          // 아니오: 수정사유 없이 저장
          processSave(null)
        }
      )
    } else {
      // 신규 등록은 바로 저장
      processSave()
    }
  }, [formik, isEditMode, processSave, openDialog, isFormInitialized])

  // 취소 핸들러
  const handleCancel = useCallback(() => {
    navigate('/customer/Customer')
  }, [navigate])

  const rprsCustYnOptions = [
    { val: true, txt: '대표거래처' },
    { val: false, txt: '부속거래처' },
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

  const reqPossTstLimitYnOptions = [
    { val: true, txt: '제한' },
    { val: false, txt: '제한없음' },
  ]

  return {
    isCodeDuplicate,
    isEditMode,
    handleDuplicateCheck,
    handleErpCodeCheck,
    handleBillPublYnChange,
    handleFrgnAcctYnChange,
    handleSave,
    handleCancel,
    formik,
    custDivOptions,
    custTypeOptions,
    custStatusOptions,
    custHospTypeOptions,
    rprsCustYnOptions,
    studyProjCustYnOptions,
    addtaxInclYnOptions,
    outamtWritingYnOptions,
    frgnAcctYnOptions,
    billPublYnOptions,
    rprsAcctBillCombPublYnOptions,
    reqDivOptions,
    reqPossTstLimitYnOptions,
    salesOfficeOptions,
    salesRepOptions,
    gcgPickupRepOptions,
    payMethodOptions,
    cellChargeTypeOptions,
    sampleCollectorOptions,
    countryOptions,
    currencyOptions,
    languageOptions,
    dayOptions,
    payRtdayOptions,
    directAcctCdNmDisplay,
    rprsCustCdNmDisplay,
    directAcctCdNmAutoCompleteHandleChange,
    rprsCustCdNmAutoCompleteHandleChange,
    handleCareInstChange,
    isSystemCodesLoading,
    isSystemCodesLoaded,
  }
}
