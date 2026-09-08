import { FormInput, FormRadioGroups, FormSelect } from '@/components'
import { CustContactResponse } from '@/core/dto/customer/custContact.dto'
import {
  AdditionalInfo,
  RefItem,
  RefItemSaveCommand,
  TestRequestPatientResponse,
  TestRequestPatientSearchParam,
  TestRequestResponse,
  TestRequestSaveCommand,
  TstItems,
  TstSimpleItems,
} from '@/core/dto/tst/testRequest.dto'
import { TestReferenceResponse } from '@/core/dto/tst/tstReference.dto'
import customerService from '@/core/services/customer/customer.service'
import testRequestService from '@/core/services/tst/testRequest.service'
import tstReferenceService from '@/core/services/tst/tstReference.service'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { IconDownload, IconFile } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import {
  PatientDocRow,
  usePatientDocuments,
} from '@hooks/tst/usePatientDocuments'
import dayjs from 'dayjs'
import isSameOrAfter from 'dayjs/plugin/isSameOrAfter'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { useLocation } from 'react-router-dom'

dayjs.extend(isSameOrAfter)

export function parseOptionsFromRegex(dataFormat?: string): string[] {
  if (!dataFormat) return []
  const match = dataFormat.match(/\(([^)]+)\)/)
  if (!match) return []
  return match[1].split('|').map(s => s.trim())
}

export function getExamplesFromDataFormat(dataFormat?: string): string | undefined {
  if (!dataFormat) return undefined
  try {
    const regex = new RegExp(dataFormat)

    // ^.{0,N}$ 패턴 → 최대 글자수 안내
    const maxLenMatch = dataFormat.match(/^\^?\.\{0,(\d+)\}\$?$/)
    if (maxLenMatch) return `최대 ${maxLenMatch[1]}자`

    // 일반 문자열도 통과하는 패턴이면 숫자 예시가 의미 없음
    if (regex.test('abc') || regex.test('ABC') || regex.test('가나다'))
      return undefined

    const acceptsDecimal = regex.test('1.5') || regex.test('0.1')

    // 0~9999 범위에서 통과하는 min/max 탐색
    const MAX_TEST = 9999
    let min: number | null = null
    let max: number | null = null
    for (let i = 0; i <= MAX_TEST; i++) {
      if (regex.test(String(i))) {
        if (min === null) min = i
        max = i
      }
    }

    const bounded = min !== null && max !== null && max < MAX_TEST
    if (bounded) {
      return acceptsDecimal
        ? `숫자 ${min} ~ ${max} (소수점 허용)`
        : `숫자 ${min} ~ ${max}`
    }

    if (acceptsDecimal) return '숫자 (소수점 허용)'
    if (min !== null) return '숫자'
  } catch {}
  return undefined
}

// Stable cell component to prevent focus loss when DataTable re-renders
const RefItemInputCell = React.memo(
  ({
    rowData,
    externalValue,
    onValueChange,
    patientKey,
  }: {
    rowData: AdditionalInfo
    externalValue: any
    onValueChange: (refItemId: string, value: any) => void
    patientKey: string
  }) => {
    const [localValue, setLocalValue] = useState(externalValue ?? '')
    // Track IME composition state to avoid triggering parent state updates
    // on every Korean keystroke — only propagate the final committed value.
    const isComposingRef = useRef(false)

    useEffect(() => {
      setLocalValue(externalValue ?? '')
    }, [externalValue])

    const handleChange = useCallback(
      (e: any) => {
        const newValue = e?.target?.value !== undefined ? e.target.value : e
        setLocalValue(newValue)
        // During IME composition (e.g. Korean), skip parent update.
        // onCompositionEnd will trigger handleChange again with isComposing=false.
        if (!isComposingRef.current) {
          onValueChange(rowData.refItemId, newValue)
        }
      },
      [rowData.refItemId, onValueChange]
    )

    const handleCompositionStart = useCallback(() => {
      isComposingRef.current = true
    }, [])

    const handleCompositionEnd = useCallback(
      (e: React.CompositionEvent<HTMLInputElement>) => {
        isComposingRef.current = false
        // When ArrowRight commits Korean IME, onChange may not fire because
        // the displayed value was already showing the final character.
        // Explicitly push the committed value to parent here to be safe.
        const currentValue = (e.target as HTMLInputElement).value
        setLocalValue(currentValue)
        onValueChange(rowData.refItemId, currentValue)
      },
      [rowData.refItemId, onValueChange]
    )

    const handleKeyDown = useCallback((e: React.KeyboardEvent) => {
      // Stop all key events from bubbling to the DataTable.
      // Arrow keys (especially ArrowRight) can commit Korean IME composition
      // and must not be intercepted by PrimeReact's table navigation.
      e.stopPropagation()
    }, [])

    const inputKey = `${patientKey}-${rowData.refItemId}`

    switch (rowData.refType) {
      case 'TA_SB': {
        const options = parseOptionsFromRegex(rowData.dataFormat).map(v => ({
          label: v,
          value: v,
        }))
        return (
          <FormSelect
            key={inputKey}
            name={rowData.refItemId}
            value={localValue}
            onChange={handleChange}
            onKeyDown={handleKeyDown}
            options={options}
            optionLabel='label'
            optionValue='value'
          />
        )
      }
      case 'TA_RB': {
        const radioOptions = parseOptionsFromRegex(rowData.dataFormat).map(
          v => ({ val: v, txt: v })
        )
        return (
          <div
            key={inputKey}
            className='flex justify-center'
            onKeyDown={handleKeyDown}
          >
            <FormRadioGroups
              inputData={radioOptions}
              name={rowData.refItemId}
              value={localValue}
              onChange={handleChange}
            />
          </div>
        )
      }
      case 'TA_IB':
      default:
        return (
          <FormInput
            key={inputKey}
            name={rowData.refItemId}
            placeholder={getExamplesFromDataFormat(rowData.dataFormat)}
            value={localValue}
            onChange={handleChange}
            onKeyDown={handleKeyDown}
            onCompositionStart={handleCompositionStart}
            onCompositionEnd={handleCompositionEnd}
          />
        )
    }
  }
)

const initialPatientSearchValues: TestRequestPatientSearchParam = {
  startTstReqDt: dayjs().subtract(1, 'month').format('YYYY-MM-DD'),
  endTstReqDt: dayjs().format('YYYY-MM-DD'),
  startTstReqNo: null,
  endTstReqNo: null,
  deptCd: null,
  custCdNm: null,
  custCd: null,
  custCds: [],
  patNm: null,
  // 신규 파라미터 (백엔드 미지원, 추후 추가 예정)
  directAcctCd: null,
  directAcctNm: null,
  directAcctCdNm: null,
  hospChartNo: null,
  creator: null,
  creatorNm: null,
  creatorIdNm: null,
  empUserId: null,
  empUserNm: null,
  empUserIdNm: null,
  salsTeamCd: null,
  useYn: true,
}

type TestRequestSelectedServiceItem = TstSimpleItems & {
  spcmCd?: string
  spcmOptions?: { label: string; value: string }[]
  creator?: string
  createDtime?: string
}

type TestRequestDraft = {
  values: TestRequestPatientSearchParam
  searchParam: TestRequestPatientSearchParam
  patientInfo: Partial<TestRequestResponse>
  selectedTestRequest: any | null
  selectedServices: TestRequestSelectedServiceItem[]
  selectedItemsInServiceList: TestRequestSelectedServiceItem[]
  localCheckedPatients: any[]
  addOnItems: AdditionalInfo[]
  addOnItemsValues: { [refItemId: string]: any }
  keepFieldsOnNew: {
    mediSbjtNm: boolean
    sikRoom: boolean
    drNm: boolean
    spcmTakeDt: boolean
    spcmCnt: boolean
    tstReqDivCd: boolean
    branchCd: boolean
    bzoffiCd: boolean
    custCd: boolean
  }
  serviceSearchTerm: string
  // 의뢰지/동의서는 조회 전용이 되어 드래프트에 담지 않는다.
  // 보관 주체가 LIMS(S3)로 넘어가면서 화면에서 파일을 추가/삭제하지 않기 때문이다.
}

export const useTestRequest = () => {
  const { pageTitle } = usePageManagement('검사의뢰등록')
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { openDialog: openBarcodeDlg } = useDialog(DialogType.BarcodePrintDlg)
  const customerSearchDlg = useDialog(DialogType.CustomerSearchDlg)
  const location = useLocation()
  const copySource = (location.state as any)?.copySource as
    | {
        tstReqDt: string
        tstReqNo: string
        deptCd: string | null
        startTstReqDt?: string | null
        endTstReqDt?: string | null
      }
    | undefined
  const copyInitializedRef = useRef(false)
  const isDraftReadyRef = useRef(false)
  const draftRestoredRef = useRef(false)
  const addOnDraftRestoredRef = useRef(false) // fetchAdditionalInfo 전용 - draftRestoredRef와 독립
  const { useCodeOptions, getSystemCodeName } = useSystemCode([
    'RQST',
    'GD',
    'RQDV',
    'LG',
    'SLTM',
    'TST_REQ_DOC',
  ])
  const rqstOptions = useCodeOptions('RQST')
  const rqdvOptions = useCodeOptions('RQDV')
  const gdOptions = useCodeOptions('GD')
  const lgOptions = useCodeOptions('LG')
  // makeCodeOptions()는 매 렌더마다 새 배열 참조를 반환하므로 string으로 안정화
  const rqdvDefault = rqdvOptions[0]?.value || ''
  const lgDefault = lgOptions[0]?.value || ''
  const [salesOfficeOptions, setSalesOfficeOptions] = useState<any[]>([])
  const [custListRefreshKey, setCustListRefreshKey] = useState(0)
  const [selectedTestRequest, setSelectedTestRequest] = useState<any | null>(
    null
  )
  const selectedTestRequestRef = useRef<any | null>(null)
  selectedTestRequestRef.current = selectedTestRequest

  const [patientInfo, setPatientInfo] = useState<Partial<TestRequestResponse>>(
    {}
  )
  const [originalData, setOriginalData] = useState<{
    patientInfo: Partial<TestRequestResponse> | null
    addOnItemsValues: { [refItemId: string]: any }
    tstCds: string[]
    addOnItems: AdditionalInfo[]
  }>({
    patientInfo: null,
    addOnItemsValues: {},
    tstCds: [],
    addOnItems: [],
  })

  // 의뢰지/동의서 훅 (조회 전용).
  // 파일 업로드·삭제는 제거되었다. 보관 주체가 LIMS(S3)이고 ARIS 는 조회만 한다.
  const {
    documents,
    loadDocuments,
    clearDocuments,
    viewerDocs,
    viewerIndex,
    openViewer,
    closeViewer,
    downloadDocument,
    downloadingId,
  } = usePatientDocuments()
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [searchFormCustDisplay, setSearchFormCustDisplay] = useState('')
  const [patientInfoCustOptions, setPatientInfoCustOptions] = useState<any[]>(
    []
  )
  const [isLoadingCustomers, setIsLoadingCustomers] = useState(false)
  const [isLoadingBranches, setIsLoadingBranches] = useState(false)
  const [isLoadingDepts, setIsLoadingDepts] = useState(false)
  const [deptBusinessOptions, setDeptBusinessOptions] = useState<any[]>([])
  const [deptCdOptions, setDeptCdOptions] = useState<any[]>([])
  const [rawDeptCdOptions, setRawDeptCdOptions] = useState<any[]>([])
  const [branchBcdLength, setBranchBcdLength] = useState(0)
  const [barcodeRange, setBarcodeRange] = useState({
    start: '0001',
    end: '4999',
  })
  const resolveBarcodeRange = (dept: any) => ({
    start: dept?.barcodeStartNo ? dept.barcodeStartNo.slice(-4) : '0001',
    end: dept?.barcodeEndNo ? dept.barcodeEndNo.slice(-4) : '4999',
  })
  const [tstServiceData, setTstServiceData] = useState<TstSimpleItems[]>([])
  const [serviceSearchTerm, setServiceSearchTerm] = useState('')

  const [selectedServices, setSelectedServices] = useState<
    TestRequestSelectedServiceItem[]
  >([])

  const filteredTstServiceData = useMemo(() => {
    const isEdit = !!selectedTestRequest?.patientId
    // 이미 저장된 항목만 제외 (등록 중 새로 추가한 항목은 더블클릭으로 제거 가능하도록 유지)
    const savedTstCds = new Set(originalData.tstCds)

    return tstServiceData.filter(service => {
      if (isEdit && savedTstCds.has(service.tstCd)) return false
      if (!serviceSearchTerm) return true
      return (
        service.tstCd.toLowerCase().includes(serviceSearchTerm.toLowerCase()) ||
        service.tstNm.toLowerCase().includes(serviceSearchTerm.toLowerCase())
      )
    })
  }, [
    tstServiceData,
    serviceSearchTerm,
    originalData.tstCds,
    selectedTestRequest?.patientId,
  ])
  const handleSpcmCdChange = useCallback((tstCd: string, spcmCd: string) => {
    setSelectedServices(prev =>
      prev.map(service =>
        service.tstCd === tstCd ? { ...service, spcmCd } : service
      )
    )
  }, [])
  const [selectedItemsInServiceList, setSelectedItemsInServiceList] = useState<
    TestRequestSelectedServiceItem[]
  >([])
  const [checkedPatients, setCheckedPatients] = useState<TstSimpleItems[]>([])
  const [localCheckedPatients, setLocalCheckedPatients] = useState<any[]>([])
  const [tstReqNoParts, setTstReqNoParts] = useState({ part1: '', part2: '' })
  const [addOnItems, setAddOnItems] = useState<AdditionalInfo[]>([])
  const [addOnItemsValues, setAddOnItemsValues] = useState<{
    [refItemId: string]: any
  }>({})
  const [refCdOptions, setRefCdOptions] = useState<TestReferenceResponse[]>([])
  const [selectedAddOnItems, setSelectedAddOnItems] = useState<
    AdditionalInfo[]
  >([])
  const [isLoading, setIsLoading] = useState(false)

  // 체크박스 상태 관리
  const [keepFieldsOnNew, setKeepFieldsOnNew] = useState({
    mediSbjtNm: false, // check01
    sikRoom: false, // check02
    drNm: false, // check03
    spcmTakeDt: false, // check04
    spcmCnt: false, // check05
    tstReqDivCd: false, // check06
    branchCd: false, // check07
    bzoffiCd: false, // check07
    custCd: false, // check08
  })

  const [deptUsers, setDeptUsers] = useState<CustContactResponse[]>([])

  useEffect(() => {
    const fetchDeptUsers = async () => {
      if (!patientInfo.custMstId) {
        setDeptUsers([])
        return
      }

      const response = await testRequestService.getCustContacts(
        patientInfo.custMstId
      )
      setDeptUsers(response.data.content)
    }

    fetchDeptUsers()
  }, [patientInfo.custMstId])

  const handleAddOnItemValueChange = (refItemId: string, value: any) => {
    setAddOnItemsValues(prev => ({ ...prev, [refItemId]: value }))
  }

  useEffect(() => {
    const fullTstReqNo = patientInfo.tstReqNo?.toString() || ''
    const currentBranchBcdLength = branchBcdLength

    setTstReqNoParts({
      part1: fullTstReqNo.slice(0, currentBranchBcdLength),
      part2: fullTstReqNo.slice(currentBranchBcdLength),
    })
  }, [patientInfo.tstReqNo, branchBcdLength])

  const handleTstReqNoChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target
    let newParts
    if (name === 'tstReqNo3') {
      newParts = { ...tstReqNoParts, part1: value }
    } else {
      newParts = { ...tstReqNoParts, part2: value }
    }
    setTstReqNoParts(newParts)
    const combined = `${newParts.part1}${newParts.part2}`
    setPatientInfo(prev => ({ ...prev, tstReqNo: combined }))
  }

  const {
    values,
    handleChange: formikHandleChange,
    submitForm: originalSubmitForm,
    searchParam,
    handleReset: handleSearchFormReset,
    formik,
    setSearchParams,
  } = useSearchForm(initialPatientSearchValues, () => {})
  const { getDraft, saveDraft } = usePageDraft<TestRequestDraft>({
    version: 1,
  })

  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      draftRestoredRef.current = true
      addOnDraftRestoredRef.current = true
      setSearchParams(draft.searchParam)
      formik.setValues(draft.values)
      setPatientInfo(draft.patientInfo)
      setSelectedTestRequest(draft.selectedTestRequest)
      setSelectedServices(draft.selectedServices)
      setSelectedItemsInServiceList(draft.selectedItemsInServiceList)
      setLocalCheckedPatients(draft.localCheckedPatients)
      setAddOnItems(draft.addOnItems ?? [])
      setAddOnItemsValues(draft.addOnItemsValues)
      setKeepFieldsOnNew(draft.keepFieldsOnNew)
      setServiceSearchTerm(draft.serviceSearchTerm)
      // 의뢰지/동의서는 조회 전용이라 드래프트로 복원하지 않는다.
      // 의뢰를 다시 선택하면 서버에서 최신 매핑을 읽어온다.

      if (draft.patientInfo?.branchCd) {
        void testRequestService
          .getDeptCdList(draft.patientInfo.branchCd)
          .then(response => {
            setRawDeptCdOptions(response.data)
            setDeptCdOptions(
              response.data.map((item: any) => ({
                label: item.deptNm,
                value: item.deptCd,
              }))
            )
            const selectedDept = response.data.find(
              (opt: any) => opt.deptCd === draft.patientInfo.bzoffiCd
            )
            if (selectedDept?.branchBcd) {
              setBranchBcdLength(selectedDept.branchBcd.length)
            }
            setBarcodeRange(resolveBarcodeRange(selectedDept))
          })
          .catch(() => {})
      }
    }
    // setTimeout(0) ensures save effect doesn't run with initial empty state
    // (save effect only activates after React has committed the restored state)
    setTimeout(() => {
      isDraftReadyRef.current = true
    }, 0)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const submitForm = useCallback(() => {
    return originalSubmitForm()
  }, [originalSubmitForm])

  const handleReset = useCallback(() => {
    handleSearchFormReset()
    setCustCdNmDisplay('')
    setSearchFormCustDisplay('')
  }, [handleSearchFormReset])

  useEffect(() => {
    if (!isDraftReadyRef.current) return

    saveDraft({
      values,
      searchParam,
      patientInfo,
      selectedTestRequest,
      selectedServices,
      selectedItemsInServiceList,
      localCheckedPatients,
      addOnItems,
      addOnItemsValues,
      keepFieldsOnNew,
      serviceSearchTerm,
    })
  }, [
    addOnItems,
    addOnItemsValues,
    keepFieldsOnNew,
    localCheckedPatients,
    patientInfo,
    saveDraft,
    searchParam,
    selectedItemsInServiceList,
    selectedServices,
    selectedTestRequest,
    serviceSearchTerm,
    values,
  ])

  const handlePatientInfoInitialize = useCallback(() => {
    setPatientInfo(prev => {
      const newInfo: Partial<TestRequestResponse> = {
        tstReqDivCd: rqdvDefault,
        reportLanCd: lgDefault,
      }

      // 체크박스가 체크된 필드는 현재 값 유지
      if (keepFieldsOnNew.mediSbjtNm) newInfo.mediSbjtNm = prev.mediSbjtNm
      if (keepFieldsOnNew.sikRoom) newInfo.sikRoom = prev.sikRoom
      if (keepFieldsOnNew.drNm) newInfo.drNm = prev.drNm
      if (keepFieldsOnNew.spcmTakeDt) newInfo.spcmTakeDt = prev.spcmTakeDt
      if (keepFieldsOnNew.spcmCnt) newInfo.spcmCnt = prev.spcmCnt
      if (keepFieldsOnNew.tstReqDivCd) newInfo.tstReqDivCd = prev.tstReqDivCd
      if (keepFieldsOnNew.branchCd) newInfo.branchCd = prev.branchCd
      if (keepFieldsOnNew.bzoffiCd) {
        newInfo.bzoffiCd = prev.bzoffiCd
        // 의뢰번호 앞부분(영업소 접두어) 유지
        if (prev.tstReqNo) {
          newInfo.tstReqNo = prev.tstReqNo.toString().slice(0, branchBcdLength)
        }
      }
      if (keepFieldsOnNew.custCd) {
        newInfo.custCd = prev.custCd
        newInfo.custMstId = prev.custMstId
        newInfo.directAcctCd = prev.directAcctCd
      }

      return newInfo
    })
    setSelectedTestRequest(null)
    if (!keepFieldsOnNew.bzoffiCd) {
      setBarcodeRange(resolveBarcodeRange(null))
    }
    if (!keepFieldsOnNew.branchCd && !keepFieldsOnNew.bzoffiCd) {
      setDeptCdOptions([])
    }
    if (!keepFieldsOnNew.custCd) {
      setTstServiceData([])
    }
    // edit mode → 신규 전환 시에만 재조회 (단일 옵션 → 전체 목록)
    if (selectedTestRequestRef.current?.patientId) {
      setCustListRefreshKey(prev => prev + 1)
    }
    setSelectedServices([])
    setSelectedItemsInServiceList([])
    setCheckedPatients([])
    setLocalCheckedPatients([])
    setAddOnItems([])
    setAddOnItemsValues({})
    clearDocuments()
    setOriginalData({
      patientInfo: null,
      addOnItemsValues: {},
      tstCds: [],
      addOnItems: [],
    })
  }, [clearDocuments, rqdvDefault, lgDefault, keepFieldsOnNew, branchBcdLength])
  const hasDataChanged = useCallback((): boolean => {
    if (!originalData.patientInfo || !selectedTestRequest?.patientId) {
      return true
    }

    const original = originalData.patientInfo

    // Normalize value: treat empty string and null as equivalent
    const normalize = (value: any): any => {
      if (value === '' || value === null || value === undefined) {
        return null
      }
      return value
    }

    // 1. Compare Patient fields (matching TestRequestSaveCommand structure)
    const patientChanged =
      normalize(original.tstReqDt) !== normalize(patientInfo.tstReqDt) ||
      normalize(original.tstReqNo) !== normalize(patientInfo.tstReqNo) ||
      normalize(original.patNm) !== normalize(patientInfo.patNm) ||
      normalize(original.hospChartNo) !== normalize(patientInfo.hospChartNo) ||
      normalize(original.patRrn1) !== normalize(patientInfo.patRrn1) ||
      normalize(original.patBday) !== normalize(patientInfo.patBday) ||
      normalize(original.patAge) !== normalize(patientInfo.patAge) ||
      normalize(original.patGenderCd) !== normalize(patientInfo.patGenderCd) ||
      normalize(original.mediSbjtNm) !== normalize(patientInfo.mediSbjtNm) ||
      normalize(original.sikRoom) !== normalize(patientInfo.sikRoom) ||
      normalize(original.drNm) !== normalize(patientInfo.drNm) ||
      normalize(original.spcmTakeDt) !== normalize(patientInfo.spcmTakeDt) ||
      normalize(original.spcmCnt) !== normalize(patientInfo.spcmCnt) ||
      normalize(original.memo) !== normalize(patientInfo.memo) ||
      normalize(original.tstReqDivCd) !== normalize(patientInfo.tstReqDivCd) ||
      normalize(original.custCd) !== normalize(patientInfo.custCd) ||
      normalize(original.directAcctCd) !==
        normalize(patientInfo.directAcctCd) ||
      normalize(original.tstReqStatCd) !==
        normalize(patientInfo.tstReqStatCd) ||
      normalize(original.reportLanCd) !== normalize(patientInfo.reportLanCd)

    if (patientChanged) return true

    // 2. Compare refItems (참조항목)
    const originalRefValues = originalData.addOnItemsValues
    const originalKeys = Object.keys(originalRefValues).filter(
      key => normalize(originalRefValues[key]) !== null
    )
    const currentKeys = Object.keys(addOnItemsValues).filter(
      key => normalize(addOnItemsValues[key]) !== null
    )

    if (originalKeys.length !== currentKeys.length) return true

    const refItemsChanged = originalKeys.some(
      key =>
        normalize(originalRefValues[key]) !== normalize(addOnItemsValues[key])
    )
    if (refItemsChanged) return true

    // 3. Compare tstItems (검사항목 추가 감지)
    const originalTstCds = new Set(originalData.tstCds)
    const newTstItemAdded = selectedServices.some(
      s => !originalTstCds.has(s.tstCd)
    )
    if (newTstItemAdded) return true

    return false
  }, [
    originalData,
    patientInfo,
    addOnItemsValues,
    selectedTestRequest,
    selectedServices,
  ])

  // 단축키 ctrl+s, ctrl+a, ctrl+x
  const handleConfirmRequest = useCallback(
    (type: 's' | 'a' | 'x') => async () => {
      // 수진자 정보 필수값 검사
      const missingPatientInfo: string[] = []
      if (!patientInfo.tstReqDt) missingPatientInfo.push('의뢰일자')
      if (!patientInfo.tstReqNo) missingPatientInfo.push('의뢰번호')
      if (!patientInfo.patNm?.trim()) missingPatientInfo.push('수진자명')
      if (!patientInfo.tstReqDivCd) missingPatientInfo.push('의뢰구분')
      if (!patientInfo.reportLanCd) missingPatientInfo.push('결과지')

      if (missingPatientInfo.length > 0) {
        const message = `수진자정보 필수값을 입력 부탁드립니다.\n- ${missingPatientInfo.join('\n- ')}`
        openAlert('검사의뢰등록', message)
        return
      }

      if (selectedServices.length === 0) {
        openAlert('검사의뢰등록', '검사항목을 선택해주세요.')
        return
      }
      const part2 = tstReqNoParts.part2
      const part2AsNumber = parseInt(part2, 10)

      const rangeStart = parseInt(barcodeRange.start, 10)
      const rangeEnd = parseInt(barcodeRange.end, 10)
      // 수정 모드에서는 범위 검증 제외 (인터페이스로 유입된 5000번 이상 의뢰번호 수정 허용)
      if (
        !selectedTestRequest?.patientId &&
        (!/^\d{4}$/.test(part2) ||
          part2AsNumber < rangeStart ||
          part2AsNumber > rangeEnd)
      ) {
        openAlert(
          '검사의뢰등록',
          `의뢰번호는 ${barcodeRange.start}-${barcodeRange.end} 사이의 4자리 숫자여야 합니다.`
        )
        return
      }

      // Change detection for existing patients
      if (selectedTestRequest?.patientId) {
        if (!hasDataChanged()) {
          openAlert('검사의뢰등록', '변경된 내용이 없습니다.')
          return
        }
      }

      // 추가등록항목 필수값 검사
      const missingAddOnItems = addOnItems
        .filter(item => {
          if (item.estlYn) {
            const value = addOnItemsValues[item.refItemId]
            return (
              value === null ||
              value === undefined ||
              (typeof value === 'string' && value.trim() === '')
            )
          }
          return false
        })
        .map(item => item.refNm)

      if (missingAddOnItems.length > 0) {
        const message = `추가등록항목 필수값을 입력 부탁드립니다.\n- ${missingAddOnItems.join('\n- ')}`
        openAlert('검사의뢰등록', message)
        return
      }

      // 추가등록항목 형식 검사 (dataFormat regex, TA_SB/TA_RB 제외)
      const invalidFormatItems = addOnItems.filter(item => {
        if (item.refType === 'TA_SB' || item.refType === 'TA_RB') return false
        if (!item.dataFormat) return false
        const value = addOnItemsValues[item.refItemId]
        if (!value || (typeof value === 'string' && value.trim() === ''))
          return false
        return !new RegExp(item.dataFormat).test(value)
      })

      if (invalidFormatItems.length > 0) {
        const message = `추가등록항목 형식이 올바르지 않습니다.\n${invalidFormatItems
          .map(i => {
            const hint = getExamplesFromDataFormat(i.dataFormat)
            return `- ${i.refNm}${hint ? ` (${hint})` : ''}`
          })
          .join('\n')}`
        openAlert('검사의뢰등록', message)
        return
      }

      openConfirm('검사의뢰등록', '확정 또는 수정 하시겠습니까?', async () => {
        // 의뢰 확정 시 파일을 업로드하지 않는다.
        // 의뢰서/동의서 보관 주체가 LIMS(S3)로 넘어가면서 ARIS 는 파일을 저장하지 않는다.
        // (버튼만 지우고 이 경로를 남기면 state 에 들어온 파일이 확정 시 업로드되어 버린다)

        const tstItems: TstItems[] = selectedServices.map(service => ({
          tstCd: service.tstCd,
          tstNm: service.tstNm,
          spcmCd: service.spcmCd,
        }))

        const refItems = addOnItems
          .filter(item => {
            const value = addOnItemsValues[item.refItemId]
            const hasValue =
              value !== null &&
              value !== undefined &&
              (typeof value !== 'string' || value.trim() !== '')
            // 필수 항목이거나, 값이 있는 경우에만 포함
            return item.estlYn || hasValue
          })
          .map(item => ({
            refItemCd: item.refItemId,
            refCd: item.refCd,
            refNm: item.refNm,
            refCont: addOnItemsValues[item.refItemId] || '',
          }))

        let tstReqStatCd
        switch (
          type // 단축기 Ctrl+s, Ctrl+a, Ctrl+x
        ) {
          case 's':
          case 'a':
            tstReqStatCd = 'RQST_S'
            break
          case 'x':
            tstReqStatCd = 'RQST_S'
            break
        }

        const formatToDateTime = (
          dateString: string | undefined
        ): string | undefined => {
          if (typeof dateString === 'string' && dateString.length === 10) {
            return dayjs(dateString).format('YYYY-MM-DDTHH:mm:ss')
          }
          return dateString
        }

        // Convert empty strings to null for backend compatibility
        const toNullIfEmpty = (value: any): any => {
          if (typeof value === 'string' && value.trim() === '') {
            return null
          }
          return value
        }

        const patientDataWithFormattedDate = {
          ...patientInfo,
          tstReqDt: formatToDateTime(patientInfo.tstReqDt),
          patBday: formatToDateTime(patientInfo.patBday),
          spcmTakeDt: formatToDateTime(patientInfo.spcmTakeDt),
          // 첨부파일 그룹은 ARIS 가 더 이상 만들지 않는다. 기존 값을 그대로 유지한다.
          atchFileGrupId: patientInfo.atchFileGrupId,
          // Convert empty strings to null for all optional string fields
          patNm: toNullIfEmpty(patientInfo.patNm),
          hospChartNo: toNullIfEmpty(patientInfo.hospChartNo),
          patRrn1: toNullIfEmpty(patientInfo.patRrn1),
          patAge: toNullIfEmpty(patientInfo.patAge),
          patGenderCd: toNullIfEmpty(patientInfo.patGenderCd),
          mediSbjtNm: toNullIfEmpty(patientInfo.mediSbjtNm),
          sikRoom: toNullIfEmpty(patientInfo.sikRoom),
          drNm: toNullIfEmpty(patientInfo.drNm),
          spcmCnt: toNullIfEmpty(patientInfo.spcmCnt),
          memo: toNullIfEmpty(patientInfo.memo),
          telNo: toNullIfEmpty(patientInfo.telNo),
          custCd: toNullIfEmpty(patientInfo.custCd),
          custNm: toNullIfEmpty(patientInfo.custNm),
          branchCd: toNullIfEmpty(patientInfo.branchCd),
          bzoffiCd: toNullIfEmpty(patientInfo.bzoffiCd),
          custMstId: toNullIfEmpty(patientInfo.custMstId),
        }

        // 기존 데이터 여부 확인
        const isExistingData = !!selectedTestRequest?.patientId

        const finalPayload: Partial<TestRequestSaveCommand> = {
          ...patientDataWithFormattedDate,
          tstItems,
          refItems,
          tstReqStatCd,
          tstReqPathCd: 'RITP_AILIS', // 검사의뢰등록 의뢰경로 코드(의뢰에 넣을 때는 고객의 연동정보가 아닌 화면 베이스로)
          hstCd: isExistingData ? 'HST_M' : 'HST_C',
          hstMemo: isExistingData ? '검사의뢰수정' : '검사의뢰등록',
          spcmStatCd: 'SPCM_ST_S00', // 검체상태코드 정상
        }

        try {
          let saveResponse

          if (isExistingData) {
            // 업데이트 로직
            saveResponse = await testRequestService.saveRequest(
              finalPayload as TestRequestSaveCommand
            )
          } else {
            // 신규 등록 로직
            const currentTstReqDt = patientInfo.tstReqDt!!
            const currentTstReqNo = parseInt(patientInfo.tstReqNo || '0', 10)

            const existsResponse = await testRequestService.checkRequestExists(
              currentTstReqDt,
              currentTstReqNo
            )

            if (existsResponse.data) {
              openAlert(
                '검사의뢰등록',
                '이미 존재하는 의뢰번호입니다. 다른 의뢰번호를 입력해주세요.'
              )
              return
            }
            saveResponse = await testRequestService.saveRequest(
              finalPayload as TestRequestSaveCommand
            )
          }
          const { patientId } = saveResponse.data

          const actualPatientId = selectedTestRequest?.patientId ?? patientId
          if (!selectedTestRequest?.patientId && patientId) {
            setPatientInfo(prev => ({ ...prev, patientId }))
          }

          openAlert('검사의뢰등록', '의뢰 성공')
          setSearchParams({ ...values })

          // 저장 후 의뢰지/동의서 목록을 다시 읽는다.
          // 첨부파일 그룹을 갱신하던 로직은 제거했다 - 이제 문서는 LIMS 매핑에서 온다.
          await loadDocuments(
            saveResponse.data.tstReqDt ?? patientInfo.tstReqDt,
            saveResponse.data.tstReqNo ?? patientInfo.tstReqNo
          )

          // 확정 후 다음
          if (type === 'x') {
            handlePatientInfoInitialize()
          } else {
            // '확정': 저장된 환자를 선택한 것처럼 detail 로드
            setSelectedTestRequest({
              patientId: actualPatientId,
              tstReqDt: saveResponse.data.tstReqDt ?? patientInfo.tstReqDt,
              tstReqNo: saveResponse.data.tstReqNo ?? patientInfo.tstReqNo,
            })
          }
        } catch (error) {
          console.error('Failed to save request:', error)
          openAlert('검사의뢰등록', '의뢰 실패')
        }
      }) // openConfirm
    },
    [
      selectedTestRequest,
      hasDataChanged,
      openAlert,
      openConfirm,
      patientInfo,
      selectedServices,
      addOnItems,
      addOnItemsValues,
      loadDocuments,
      handlePatientInfoInitialize,
      setSearchParams,
      values,
    ]
  )

  const handleChange = useCallback(
    (
      e:
        | React.ChangeEvent<HTMLInputElement>
        | { target: { name: string; value: any } }
    ) => {
      const { name, value } = e.target

      if (value instanceof Date) {
        const formattedDate = dayjs(value).format('YYYY-MM-DD')
        formik.setFieldValue(name, formattedDate)
        return
      }

      formikHandleChange(e as React.ChangeEvent<HTMLInputElement>)
    },
    [formik, formikHandleChange]
  )

  const handlePatientSelectionChange = (e: any) => {
    setLocalCheckedPatients(e.value)
    if (setCheckedPatients) {
      setCheckedPatients(e.value)
    }
  }

  const handlePatientInfoChange = useCallback(
    (
      e:
        | React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
        | { target: { name: string; value: any } }
    ) => {
      const { name, value } = e.target

      setPatientInfo(prev => {
        const newState = { ...prev, [name]: value }

        if (name === 'patBday') {
          if (value) {
            const birthDate = value instanceof Date ? value : new Date(value)
            if (!isNaN(birthDate.getTime())) {
              const today = new Date()
              let age = today.getFullYear() - birthDate.getFullYear()
              const monthDiff = today.getMonth() - birthDate.getMonth()
              if (
                monthDiff < 0 ||
                (monthDiff === 0 && today.getDate() < birthDate.getDate())
              ) {
                age--
              }
              newState.patAge = age >= 0 ? String(age) : ''
            }
          } else {
            newState.patAge = ''
          }
        }

        if (name === 'bzoffiCd') {
          const selectedDept = rawDeptCdOptions.find(
            opt => opt.deptCd === value
          )
          if (selectedDept) {
            const newPart1 = selectedDept.branchBcd || ''
            newState.tstReqNo = `${newPart1}${tstReqNoParts.part2}`
            setBranchBcdLength(newPart1.length)
            setBarcodeRange(resolveBarcodeRange(selectedDept))
          } else {
            newState.tstReqNo = `${tstReqNoParts.part2}`
            setBranchBcdLength(0)
            setBarcodeRange(resolveBarcodeRange(null))
          }
        }

        if (name === 'custCd') {
          const selectedCustomer = patientInfoCustOptions.find(
            option => option.value === value
          )
          if (selectedCustomer) {
            newState.custMstId = selectedCustomer.custMstId
            newState.directAcctCd = selectedCustomer.directAcctCd
            newState.telNo = selectedCustomer.telNo
            // Auto-set tstReqDivCd from customer's reqDivCd
            // (RQDV_NR will be enabled for user to change, others will be disabled)
            if (selectedCustomer.reqDivCd) {
              newState.tstReqDivCd = selectedCustomer.reqDivCd
            }
            if (selectedCustomer.useLangCd) {
              newState.reportLanCd = selectedCustomer.useLangCd
            }
          } else {
            newState.custMstId = undefined
            newState.directAcctCd = undefined
            newState.telNo = undefined
          }
        }
        return newState
      })
    },
    [
      patientInfoCustOptions,
      rawDeptCdOptions,
      tstReqNoParts.part2,
      setBranchBcdLength,
    ]
  )

  const handleDeptBusinessChange = useCallback(
    async (e: { target: { name: string; value: any } }) => {
      const { name, value } = e.target
      handlePatientInfoChange({ target: { name, value } })
      handlePatientInfoChange({ target: { name: 'bzoffiCd', value: '' } })
      handlePatientInfoChange({ target: { name: 'custCd', value: '' } })

      if (value) {
        setIsLoadingDepts(true)
        try {
          const response = await testRequestService.getDeptCdList(value)
          setRawDeptCdOptions(response.data)
          const options = response.data.map((item: any) => ({
            label: item.deptNm,
            value: item.deptCd,
          }))
          setDeptCdOptions(options)
        } catch (error) {
          console.error('Failed to fetch dept cd list:', error)
          setRawDeptCdOptions([])
          setDeptCdOptions([])
        } finally {
          setIsLoadingDepts(false)
        }
      } else {
        setRawDeptCdOptions([])
        setDeptCdOptions([])
        setBarcodeRange(resolveBarcodeRange(null))
      }
    },
    [handlePatientInfoChange]
  )

  const handleCustomerSelectFromDlg = useCallback(
    async (selected: any) => {
      if (!selected?.custMstId) return
      try {
        const custDetailRes = await customerService.getCustBasic(
          selected.custMstId
        )
        const custDetail = custDetailRes.data
        const branchCd = custDetail.branchCd

        let deptData: any[] = []
        if (branchCd) {
          const deptRes = await testRequestService.getDeptCdList(branchCd)
          deptData = deptRes.data
          setRawDeptCdOptions(deptData)
          setDeptCdOptions(
            deptData.map((item: any) => ({
              label: item.deptNm,
              value: item.deptCd,
            }))
          )
        } else {
          setRawDeptCdOptions([])
          setDeptCdOptions([])
        }

        const bzoffiCd = custDetail.bzoffiCd
        const selectedDept = deptData.find(
          (opt: any) => opt.deptCd === bzoffiCd
        )
        const newBranchBcd = selectedDept?.branchBcd || ''
        setBranchBcdLength(newBranchBcd.length)
        setBarcodeRange(resolveBarcodeRange(selectedDept))

        setPatientInfo(prev => ({
          ...prev,
          branchCd: branchCd || undefined,
          bzoffiCd: bzoffiCd || undefined,
          custCd: custDetail.custCd,
          custNm: custDetail.custNm,
          custMstId: custDetail.custMstId,
          directAcctCd: custDetail.directAcctCd,
          telNo: custDetail.telNo,
          tstReqDivCd: custDetail.reqDivCd || prev.tstReqDivCd,
          reportLanCd: custDetail.useLangCd || prev.reportLanCd,
          tstReqNo: `${newBranchBcd}${tstReqNoParts.part2}`,
        }))
      } catch (error) {
        console.error('Failed to fetch customer detail:', error)
        openAlert('고객 조회', '고객 정보를 가져오는데 실패했습니다.')
      }
    },
    [tstReqNoParts.part2, openAlert]
  )

  const handleOpenCustomerSearchDlg = useCallback(() => {
    customerSearchDlg.openDialog({
      actions: {
        onSelect: handleCustomerSelectFromDlg,
      },
    })
  }, [customerSearchDlg, handleCustomerSelectFromDlg])

  // 우측 조회필터의 고객 선택: 검색다이얼로그가 넘긴 row를 그대로 사용(상세 재조회 불필요).
  // 영업소는 그 고객의 bzoffiCd로 자동 파생되며, 더 이상 독립적인 검색조건이 아니다.
  const handleSearchFormCustomerSelectFromDlg = useCallback(
    (selected: any) => {
      if (!selected?.custCd) return
      formik.setFieldValue('custCd', selected.custCd)
      formik.setFieldValue('deptCd', selected.bzoffiCd || null)
      setSearchFormCustDisplay(`${selected.custNm}(${selected.custCd})`)
    },
    [formik]
  )

  const handleOpenSearchFormCustomerSearchDlg = useCallback(() => {
    customerSearchDlg.openDialog({
      actions: {
        onSelect: handleSearchFormCustomerSelectFromDlg,
      },
    })
  }, [customerSearchDlg, handleSearchFormCustomerSelectFromDlg])

  const handleDateChange = (e: {
    value: Date | null
    target: { name: string }
  }) => {
    const { name } = e.target
    const formattedDate = e.value ? dayjs(e.value).format('YYYY-MM-DD') : null
    formik.setFieldValue(name, formattedDate)
  }

  const handleServiceRowDoubleClick = useCallback(
    async (event: any) => {
      const clickedService: TstSimpleItems = event.data
      if (!clickedService) {
        return
      }

      const isSelected = selectedServices.some(
        s => s.tstCd === clickedService.tstCd
      )

      if (isSelected) {
        setSelectedServices(prevSelected =>
          prevSelected.filter(s => s.tstCd !== clickedService.tstCd)
        )
      } else {
        try {
          const response = await testRequestService.getSampleDetailByTestCode(
            clickedService.tstCd
          )
          const spcmOptions = response.data.map(item => ({
            label: item.spcmNm,
            value: item.spcmCd,
          }))

          const newService: TestRequestSelectedServiceItem = {
            ...clickedService,
            spcmOptions,
            spcmCd: spcmOptions.length > 0 ? spcmOptions[0].value : undefined,
          }
          setSelectedServices(prevSelected => [...prevSelected, newService])
        } catch (error) {
          console.error('Failed to fetch specimen details:', error)
          const newService: TestRequestSelectedServiceItem = {
            ...clickedService,
            spcmOptions: [],
            creator: 'user',
            createDtime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
          }
          setSelectedServices(prevSelected => [...prevSelected, newService])
        }
      }
    },
    [selectedServices]
  )

  const handleServiceListSelectionChange = useCallback((e: any) => {
    setSelectedItemsInServiceList(e.value)
  }, [])

  const isServiceItemSelectable = useCallback(
    (event: { data: any }) => {
      if (!selectedTestRequest?.patientId) return true
      return !(originalData.tstCds ?? []).includes(event.data.tstCd)
    },
    [selectedTestRequest?.patientId, originalData.tstCds]
  )

  const handleDeleteSelectedServices = useCallback(() => {
    if (!selectedItemsInServiceList.length) {
      return
    }
    const selectedTstCds = new Set(
      selectedItemsInServiceList.map(item => item.tstCd)
    )
    setSelectedServices(prev =>
      prev.filter(service => !selectedTstCds.has(service.tstCd))
    )
    setSelectedItemsInServiceList([])
  }, [selectedItemsInServiceList])

  useEffect(() => {
    const fetchInitialOptions = async () => {
      setIsLoadingBranches(true)
      try {
        const [deptLv3Res, salesOfficesRes] = await Promise.all([
          testRequestService.getDeptBusinessList(),
          testRequestService.getSalesOffices(),
        ])

        const lv3Options = deptLv3Res.data.map((item: any) => ({
          label: item.deptNm,
          value: item.deptCd,
        }))
        setDeptBusinessOptions(lv3Options)

        const salesOptions = [
          { label: '전체', value: '', branchCd: null, bzoffiCd: null },
          ...salesOfficesRes.data.map(office => ({
            ...office,
            label: office.deptNm,
            value: office.deptCd,
            branchCd: office.upDeptCd,
            bzoffiCd: office.deptCd,
          })),
        ]
        setSalesOfficeOptions(salesOptions)
      } catch (error) {
        console.error('Failed to fetch initial options:', error)
      } finally {
        setIsLoadingBranches(false)
      }
    }
    fetchInitialOptions()
  }, [])

  useEffect(() => {
    if (copySource) return // copy mode: deptCd is set by copy init
  }, [salesOfficeOptions, formik, values, setSearchParams, copySource])

  useEffect(() => {
    if (!copySource || copyInitializedRef.current) return
    if (!rqdvOptions.length || !lgOptions.length || !salesOfficeOptions.length)
      return

    const initCopyMode = async () => {
      copyInitializedRef.current = true
      try {
        const patientRes = await testRequestService.getTestRequestPatient(
          copySource.tstReqDt,
          copySource.tstReqNo
        )
        const patientData = patientRes.data

        const deptCdRes = patientData.branchCd
          ? await testRequestService.getDeptCdList(patientData.branchCd)
          : { data: [] }

        const selectedDept = deptCdRes.data.find(
          (opt: any) => opt.deptCd === patientData.bzoffiCd
        )
        const bcdLength = selectedDept?.branchBcd?.length || 0
        const bcdPrefix = selectedDept?.branchBcd || ''

        setBranchBcdLength(bcdLength)
        setBarcodeRange(resolveBarcodeRange(selectedDept))
        setRawDeptCdOptions(deptCdRes.data)
        setDeptCdOptions(
          deptCdRes.data.map((item: any) => ({
            label: item.deptNm,
            value: item.deptCd,
          }))
        )

        const services =
          patientData.tstItems && patientData.tstItems.length > 0
            ? await Promise.all(
                patientData.tstItems.map(async (item: any) => {
                  try {
                    const res =
                      await testRequestService.getSampleDetailByTestCode(
                        item.tstCd
                      )
                    return {
                      ...item,
                      creator: undefined,
                      createDtime: undefined,
                      spcmOptions: res.data.map((s: any) => ({
                        label: s.spcmNm,
                        value: s.spcmCd,
                      })),
                    }
                  } catch {
                    return {
                      ...item,
                      creator: undefined,
                      createDtime: undefined,
                      spcmOptions: [],
                    }
                  }
                })
              )
            : []
        setSelectedServices(services)

        // custMstId is not returned by getTestRequestPatient — resolve it from getCustList
        let resolvedCustMstId: string | undefined = undefined
        if (patientData.bzoffiCd && patientData.custCd) {
          try {
            const custListRes = await testRequestService.getCustList(
              patientData.bzoffiCd
            )
            const matchedCust = custListRes.data.find(
              (c: any) => c.custCd === patientData.custCd
            )
            if (matchedCust) {
              resolvedCustMstId = matchedCust.custMstId
            }
          } catch {
            // leave resolvedCustMstId undefined
          }
        }

        if (resolvedCustMstId) {
          try {
            const svcListRes =
              await testRequestService.getCustMstIdServiceList(
                resolvedCustMstId
              )
            setTstServiceData(svcListRes.data)
          } catch {
            setTstServiceData([])
          }
        }

        if (resolvedCustMstId) {
          try {
            const deptUsersRes =
              await testRequestService.getCustContacts(resolvedCustMstId)
            setDeptUsers(deptUsersRes.data.content)
          } catch {
            setDeptUsers([])
          }
        }

        if (patientData.refItems && patientData.refItems.length > 0) {
          setAddOnItems(
            patientData.refItems
              .map((item: any) => ({ ...item, refItemId: item.refCd }))
              .sort((a: any, b: any) =>
                (a.refNm ?? '').localeCompare(b.refNm ?? '')
              )
          )
          setAddOnItemsValues(
            patientData.refItems.reduce((acc: any, item: any) => {
              acc[item.refCd] = item.refCont
              return acc
            }, {})
          )
        }

        setPatientInfo({
          ...patientData,
          custMstId: resolvedCustMstId,
          tstReqDt: undefined,
          tstReqNo: bcdPrefix || undefined,
          atchFileGrupId: null,
        })

        // Use patientData.bzoffiCd as fallback — copySource.deptCd may be null
        // if TestRequestSearch loaded patients without a deptCd filter
        const deptCdForSearch = copySource.deptCd || patientData.bzoffiCd
        if (deptCdForSearch) {
          formik.setFieldValue('deptCd', deptCdForSearch)
          void setSearchParams({
            ...initialPatientSearchValues,
            deptCd: deptCdForSearch,
            ...(copySource.startTstReqDt && {
              startTstReqDt: copySource.startTstReqDt,
            }),
            ...(copySource.endTstReqDt && {
              endTstReqDt: copySource.endTstReqDt,
            }),
          })
        }
      } catch (error) {
        console.error('Failed to initialize copy mode:', error)
      }
    }

    void initCopyMode()
  }, [
    copySource,
    rqdvOptions.length,
    lgOptions.length,
    salesOfficeOptions.length,
  ])

  // 기준 항목(bts_ref_item 정의)과 저장된 항목(rbs_ref_item 값)의 합집합 조회.
  // bts_ref_item 정의만 있고 아직 값이 없는 항목도 항상 노출되어야 하며,
  // tst_cd 연관이 없는 저장 항목(추가등록정보관리로 등록된 항목)도 함께 노출되어야 함.
  // 저장/삭제 후 재조회에도 재사용된다.
  const fetchAddOnItemsUnion = useCallback(
    async (tstReqDt: string, tstReqNo: string | number, tstCds: string[]) => {
      const savedRes =
        await testRequestService.findRefItemsByTstReqDtAndTstReqNo(
          tstReqDt,
          String(tstReqNo)
        )
      const savedRefItems = savedRes.data ?? []

      let defItems: AdditionalInfo[] = []
      if (tstCds.length > 0) {
        try {
          const addonResults = await Promise.all(
            tstCds.map((tstCd: string) =>
              testRequestService.getAdditionalInfoByTestCode(tstCd)
            )
          )
          const allDefItems = addonResults.flatMap((r: any) => r.data)
          defItems = Array.from(
            new Map(allDefItems.map((item: any) => [item.refCd, item])).values()
          )
        } catch {
          // 기준 항목 조회 실패 시 저장된 항목만으로 표시
        }
      }

      const defMap = new Map(defItems.map((item: any) => [item.refCd, item]))
      const savedMap = new Map(
        savedRefItems.map((item: any) => [item.refCd, item])
      )
      const allRefCds = new Set([...defMap.keys(), ...savedMap.keys()])

      const unionAddOnItems: AdditionalInfo[] = Array.from(allRefCds)
        .map((refCd: string) => ({
          ...defMap.get(refCd),
          ...savedMap.get(refCd),
          refCd,
          refItemId: refCd,
        }))
        .sort((a: any, b: any) => (a.refNm ?? '').localeCompare(b.refNm ?? ''))

      const unionAddOnItemsValues: { [key: string]: any } = {}
      allRefCds.forEach((refCd: string) => {
        unionAddOnItemsValues[refCd] = savedMap.get(refCd)?.refCont ?? ''
      })

      return {
        addOnItems: unionAddOnItems,
        addOnItemsValues: unionAddOnItemsValues,
      }
    },
    []
  )

  useEffect(() => {
    const fetchDetailsOnSelect = async () => {
      // copy mode: initCopyMode manages patientInfo — but after save ('확정'),
      // selectedTestRequest is explicitly set, so we allow detail reload
      if (copySource && !selectedTestRequest?.patientId) return
      if (selectedTestRequest?.patientId) {
        // draft 복원 직후엔 서버 재조회로 addOnItemsValues 덮어쓰지 않도록 건너뜀
        // rqdvDefault/lgDefault가 비동기 로드될 때도 재실행되므로, 옵션이 로드된 후에만 플래그 해제
        if (draftRestoredRef.current) {
          if (rqdvDefault && lgDefault) {
            draftRestoredRef.current = false
          }
          return
        }
        setIsLoading(true)
        try {
          const patientRes = await testRequestService.getTestRequestPatient(
            selectedTestRequest.tstReqDt,
            selectedTestRequest.tstReqNo
          )
          const patientData = patientRes.data

          const deptCdRes = patientData.branchCd
            ? await testRequestService.getDeptCdList(patientData.branchCd)
            : { data: [] }

          const deptCdOpts = deptCdRes.data.map((item: any) => ({
            label: item.deptNm,
            value: item.deptCd,
          }))

          setRawDeptCdOptions(deptCdRes.data)
          const selectedDept = deptCdRes.data.find(
            (opt: any) => opt.deptCd === patientData.bzoffiCd
          )
          setBranchBcdLength(selectedDept?.branchBcd?.length || 0)
          setBarcodeRange(resolveBarcodeRange(selectedDept))

          // custMstId는 getTestRequestPatient 응답에 없으므로 getCustList에서 resolve
          let resolvedCustMstId: string | undefined
          if (patientData.bzoffiCd && patientData.custCd) {
            try {
              const custListRes = await testRequestService.getCustList(
                patientData.bzoffiCd
              )
              const matchedCust = custListRes.data.find(
                (c: any) => c.custCd === patientData.custCd
              )
              resolvedCustMstId = matchedCust?.custMstId
            } catch {
              // custMstId undefined로 유지
            }
          }
          setPatientInfo({ ...patientData, custMstId: resolvedCustMstId })
          setDeptCdOptions(deptCdOpts)

          if (patientData.tstItems && patientData.tstItems.length > 0) {
            const services = await Promise.all(
              patientData.tstItems.map(async (item: any) => {
                try {
                  const response =
                    await testRequestService.getSampleDetailByTestCode(
                      item.tstCd
                    )
                  const spcmOptions = response.data.map((spcm: any) => ({
                    label: spcm.spcmNm,
                    value: spcm.spcmCd,
                  }))
                  return { ...item, spcmOptions }
                } catch (error) {
                  console.error(
                    `Failed to fetch specimen details for ${item.tstCd}:`,
                    error
                  )
                  return { ...item, spcmOptions: [] }
                }
              })
            )
            setSelectedServices(services)
          } else {
            setSelectedServices([])
          }

          const tstCodes = (patientData.tstItems ?? []).map(
            (item: any) => item.tstCd
          )
          const {
            addOnItems: resolvedAddOnItems,
            addOnItemsValues: newAddOnValues,
          } = await fetchAddOnItemsUnion(
            patientData.tstReqDt,
            patientData.tstReqNo,
            tstCodes
          )
          setAddOnItems(resolvedAddOnItems)
          setAddOnItemsValues(newAddOnValues)
          // 의뢰지/동의서 로드.
          // 첨부파일 그룹아이디가 아니라 (의뢰일자, 의뢰번호)로 조회한다.
          await loadDocuments(patientData.tstReqDt, patientData.tstReqNo)

          // Store original data for change detection
          setOriginalData({
            patientInfo: patientData,
            addOnItemsValues: newAddOnValues,
            tstCds: patientData.tstItems?.map((item: any) => item.tstCd) || [],
            addOnItems: resolvedAddOnItems ?? [],
          })
        } catch (error) {
          setPatientInfo({
            tstReqDivCd: rqdvDefault,
            reportLanCd: lgDefault,
          })
          setDeptCdOptions([])
          setPatientInfoCustOptions([])
          setSelectedServices([])
          setAddOnItems([])
          setAddOnItemsValues({})
          clearDocuments()
          setOriginalData({
            patientInfo: null,
            addOnItemsValues: {},
            tstCds: [],
            addOnItems: [],
          })
        } finally {
          setIsLoading(false)
        }
      } else {
        if (draftRestoredRef.current) {
          // draft 복원 직후 - options 로드로 인한 재실행, patientInfo 초기화 건너뜀
          // 옵션 로드 완료 후 플래그 해제 (이후 행 선택 등 정상 동작 보장)
          if (rqdvDefault && lgDefault) {
            draftRestoredRef.current = false
          }
        } else {
          setPatientInfo({
            tstReqDivCd: rqdvDefault,
            reportLanCd: lgDefault,
          })
          setDeptCdOptions([])
          setPatientInfoCustOptions([])
          setSelectedServices([])
          setAddOnItems([])
          setAddOnItemsValues({})
          clearDocuments()
          setOriginalData({
            patientInfo: null,
            addOnItemsValues: {},
            tstCds: [],
            addOnItems: [],
          })
        }
      }
    }

    void fetchDetailsOnSelect()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [
    selectedTestRequest,
    loadDocuments,
    clearDocuments,
    rqdvDefault,
    lgDefault,
  ])

  useEffect(() => {
    const fetchCustList = async () => {
      if (patientInfo.bzoffiCd) {
        // edit mode: 고객 목록 API 불필요, patientInfo 값으로 직접 옵션 세팅
        if (selectedTestRequestRef.current?.patientId) {
          const custOpts =
            patientInfo.custCd && patientInfo.custNm
              ? [
                  {
                    label: patientInfo.custNm,
                    value: patientInfo.custCd,
                    custMstId: patientInfo.custMstId,
                    directAcctCd: patientInfo.directAcctCd,
                    telNo: patientInfo.telNo,
                    reqDivCd: patientInfo.tstReqDivCd,
                  },
                ]
              : []
          setPatientInfoCustOptions(custOpts)
          return
        }
        setIsLoadingCustomers(true)
        try {
          const custRes = await testRequestService.getCustList(
            patientInfo.bzoffiCd
          )
          const custOpts = custRes.data.map((item: any) => ({
            label: item.custNm,
            value: item.custCd,
            custMstId: item.custMstId,
            directAcctCd: item.directAcctCd,
            telNo: item.telNo,
            reqDivCd: item.reqDivCd,
            useLangCd: item.useLangCd,
          }))
          setPatientInfoCustOptions(custOpts)
        } catch (error) {
          console.error('Failed to fetch customer list:', error)
          setPatientInfoCustOptions([])
        } finally {
          setIsLoadingCustomers(false)
        }
      } else {
        setPatientInfoCustOptions([])
        setIsLoadingCustomers(false)
      }
    }
    fetchCustList()
  }, [patientInfo.bzoffiCd, custListRefreshKey])

  useEffect(() => {
    const fetchServiceList = async () => {
      if (patientInfo.custMstId) {
        try {
          const response = await testRequestService.getCustMstIdServiceList(
            patientInfo.custMstId
          )
          setTstServiceData(response.data)
        } catch (error) {
          console.error('Failed to fetch service list:', error)
          setTstServiceData([])
        }
      } else {
        setTstServiceData([])
      }
    }
    fetchServiceList()
  }, [patientInfo.custMstId])

  // 추가등록항목에 기준 검사코드 외 임의 참조항목을 추가할 때 선택할 수 있는 전체 참조코드 목록
  useEffect(() => {
    const fetchRefCdOptions = async () => {
      try {
        const response = await tstReferenceService.getSelectReferences()
        setRefCdOptions(response.data)
      } catch (error) {
        console.error('Failed to fetch reference code options:', error)
        setRefCdOptions([])
      }
    }
    fetchRefCdOptions()
  }, [])

  useEffect(() => {
    const fetchAdditionalInfo = async () => {
      if (isLoading) return
      if (copySource) return // copy mode: refItems shown as-is from source
      // draft 복원 직후 렌더에서는 skip (render 1: selectedServices=초기값[], render 2: 복원된 값으로 재조회 방지)
      // addOnDraftRestoredRef는 draftRestoredRef와 독립 — fetchDetailsOnSelect에 의해 클리어되지 않음
      if (addOnDraftRestoredRef.current) {
        addOnDraftRestoredRef.current = false
        return
      }

      // edit mode: 현재 선택된 신규 서비스 기준으로 재계산
      if (selectedTestRequest?.patientId) {
        const newTstCds = selectedServices
          .map(s => s.tstCd)
          .filter(tstCd => !originalData.tstCds.includes(tstCd))

        if (newTstCds.length === 0) {
          // 신규 서비스 없음 → 원본 addOnItems 복원
          setAddOnItems(originalData.addOnItems)
          setAddOnItemsValues(originalData.addOnItemsValues)
          return
        }

        try {
          const addonResults = await Promise.all(
            newTstCds.map(tstCd =>
              testRequestService.getAdditionalInfoByTestCode(tstCd)
            )
          )
          const allNewItems = addonResults.flatMap((r: any) => r.data)
          const originalRefCds = new Set(
            originalData.addOnItems.map(i => i.refCd)
          )
          const newUnique = Array.from(
            new Map(allNewItems.map((item: any) => [item.refCd, item])).values()
          ).filter(
            (item: any) => !originalRefCds.has(item.refCd)
          ) as AdditionalInfo[]

          // 신규 ref-item은 상단에, 기존 항목은 하단에
          setAddOnItems([
            ...newUnique.map(item => ({ ...item, refItemId: item.refCd })),
            ...originalData.addOnItems,
          ])
          setAddOnItemsValues(prev => {
            // 유효한 refCd만 유지 (원본 + 신규)
            const validRefCds = new Set([
              ...originalData.addOnItems.map(i => i.refCd),
              ...newUnique.map(i => i.refCd),
            ])
            const next: { [key: string]: any } = {}
            Object.keys(prev).forEach(key => {
              if (validRefCds.has(key)) next[key] = prev[key]
            })
            newUnique.forEach((item: any) => {
              if (next[item.refCd] === undefined)
                next[item.refCd] = item.value || ''
            })
            return next
          })
        } catch (error) {
          console.error(
            'Failed to fetch additional info for new services:',
            error
          )
        }
        return
      }

      if (selectedServices.length === 0) {
        setAddOnItems([])
        setAddOnItemsValues({})
        return
      }

      try {
        const promises = selectedServices.map(service =>
          testRequestService.getAdditionalInfoByTestCode(service.tstCd)
        )
        const results = await Promise.all(promises)

        const allItems = results.flatMap(result => result.data)

        const uniqueItems = Array.from(
          new Map(allItems.map(item => [item.refCd, item])).values()
        )

        // 키를 refCd로 통일하고, 기존 값을 덮어쓰지 않도록 수정
        const uniqueItemsWithType = uniqueItems.map(item => ({
          ...item,
          refItemId: item.refCd, // 테이블 렌더링 시 키로 사용될 값을 refCd로 통일
        }))

        setAddOnItems(
          [...uniqueItemsWithType].sort((a, b) =>
            (a.refNm ?? '').localeCompare(b.refNm ?? '')
          )
        )

        setAddOnItemsValues(prevValues => {
          const newValues = { ...prevValues } // 기존 값 복사
          uniqueItemsWithType.forEach(item => {
            // 기존에 값이 없는 경우에만 기본값으로 설정
            if (newValues[item.refItemId] === undefined) {
              newValues[item.refItemId] = item.value || ''
            }
          })
          return newValues
        })
      } catch (error) {
        console.error('Failed to fetch additional info:', error)
        setAddOnItems([])
        setAddOnItemsValues({})
      }
    }

    void fetchAdditionalInfo()
  }, [
    selectedServices,
    isLoading,
    selectedTestRequest,
    originalData.tstCds,
    originalData.addOnItems,
    originalData.addOnItemsValues,
  ])

  const selectedServiceRows = useMemo(
    () =>
      tstServiceData.filter(service =>
        selectedServices.some(selected => selected.tstCd === service.tstCd)
      ),
    [tstServiceData, selectedServices]
  )

  // 바코드 버튼
  const SearchTopBtns: DataTableTopBtn[] = useMemo(
    () => [
      {
        key: 'add',
        txt: '바코드',
        action: () =>
          openBarcodeDlg({ data: { selectedPatients: localCheckedPatients } }),
        authorities: ['AU_RQR'],
      },
    ],
    [localCheckedPatients, openBarcodeDlg]
  )

  //------------------------------- ** 컬럼 ** ---------------------------------//
  const dtColumns: ColumnProps[] = [
    {
      header: '담당자명',
      field: 'acctChargeNm',
    },
    {
      header: '전화번호',
      field: 'telno',
    },
    {
      header: '휴대폰번호',
      field: 'phno',
    },
    {
      header: '비고',
      field: 'remark',
    },
  ]

  //검사 항목
  const ServiceListColumn: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '검사코드',
      field: 'tstCd',
      style: { width: '80px' },
    },
    {
      header: '검사명',
      field: 'tstNm',
      style: { width: '120px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '검체코드',
      field: 'spcmCd',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: (rowData: TestRequestSelectedServiceItem) => (
        <FormSelect
          options={rowData.spcmOptions || []}
          value={rowData.spcmCd || ''}
          onChange={e => handleSpcmCdChange(rowData.tstCd, e.target.value)}
          optionLabel='label'
          optionValue='value'
        />
      ),
    },
    {
      header: '등록자',
      field: 'creator',
      style: { width: '80px' },
    },
    {
      header: '등록일자',
      field: 'createDtime',
      style: { width: '110px' },
      body: (rowData: TestRequestSelectedServiceItem) => {
        return rowData.createDtime?.substring(0, 10) || ''
      },
    },
  ]

  const tstColumns: ColumnProps[] = [
    {
      header: '검사코드',
      field: 'tstCd',
      style: { width: '120px' },
    },
    {
      header: '검사명',
      headerClassName: 'tst-nm-col-header',
      field: 'tstNm',
      bodyStyle: { textAlign: 'left' },
    },
  ]

  //추가 등록 항목 컬럼
  const handleAddOnItemValueChangeCb = useCallback(
    (refItemId: string, value: any) => {
      setAddOnItemsValues(prev => ({ ...prev, [refItemId]: value }))
    },
    []
  )

  const patientKey = selectedTestRequest?.patientId ?? 'new'

  // 기준(bts_ref_item) 항목 외 임의 참조항목 추가
  const handleAddOnItemAdd = useCallback(() => {
    const tempKey = `NEW_${Date.now()}`
    setAddOnItems(prev => [
      {
        refItemId: tempKey,
        refCd: '',
        refNm: '',
        estlYn: false,
      } as AdditionalInfo,
      ...prev,
    ])
  }, [])

  const handleSelectNewRefCd = useCallback(
    (tempKey: string, refCd: string) => {
      const option = refCdOptions.find(o => o.refCd === refCd)
      if (!option) return
      setAddOnItems(prev =>
        prev.map(item =>
          item.refItemId === tempKey
            ? {
                ...item,
                refItemId: refCd,
                refCd,
                refNm: option.refNm,
                refCateCd: option.refCateCd,
                refType: option.refType,
                dataFormat: option.dataFormat,
              }
            : item
        )
      )
      setAddOnItemsValues(prev => {
        const next = { ...prev }
        delete next[tempKey]
        next[refCd] = next[refCd] ?? ''
        return next
      })
    },
    [refCdOptions]
  )

  // '확정' 이전에도 추가등록항목만 개별로 저장/삭제
  const handleSaveAddOnItems = useCallback(async () => {
    if (!selectedTestRequest?.patientId) {
      openAlert('추가등록항목', '먼저 검사의뢰를 확정해주세요.')
      return
    }
    const { tstReqDt, tstReqNo } = selectedTestRequest

    const refItems: RefItem[] = addOnItems
      .filter(item => {
        const value = addOnItemsValues[item.refItemId]
        const hasValue =
          value !== null &&
          value !== undefined &&
          (typeof value !== 'string' || value.trim() !== '')
        return item.refCd && (item.estlYn || hasValue)
      })
      .map(item => ({
        refCd: item.refCd,
        refCont: addOnItemsValues[item.refItemId] || '',
      }))

    const saveCommand: RefItemSaveCommand = {
      refItems,
      hstCd: 'HST_M',
      hstMemo: '추가등록항목 저장',
    }

    try {
      await testRequestService.saveRefItemsByTstReqDtAndTstReqNo(
        tstReqDt,
        String(tstReqNo),
        saveCommand
      )
      openAlert('추가등록항목', '저장되었습니다.')
      const tstCodes = selectedServices.map(service => service.tstCd)
      const refreshed = await fetchAddOnItemsUnion(tstReqDt, tstReqNo, tstCodes)
      setAddOnItems(refreshed.addOnItems)
      setAddOnItemsValues(refreshed.addOnItemsValues)
      setOriginalData(prev => ({
        ...prev,
        addOnItems: refreshed.addOnItems,
        addOnItemsValues: refreshed.addOnItemsValues,
      }))
    } catch (error: any) {
      console.error('Failed to save additional items:', error)
      openAlert(
        '추가등록항목',
        `저장에 실패했습니다: ${error.message || error}`
      )
    }
  }, [
    selectedTestRequest,
    addOnItems,
    addOnItemsValues,
    selectedServices,
    fetchAddOnItemsUnion,
    openAlert,
  ])

  const handleDeleteAddOnItems = useCallback(async () => {
    if (!selectedTestRequest?.patientId) {
      openAlert('추가등록항목', '먼저 검사의뢰를 확정해주세요.')
      return
    }
    const refCds = selectedAddOnItems.map(item => item.refCd).filter(Boolean)
    if (refCds.length === 0) {
      openAlert('추가등록항목', '삭제할 항목을 선택해주세요.')
      return
    }
    const { tstReqDt, tstReqNo } = selectedTestRequest

    try {
      await testRequestService.deleteRefItemsByTstReqDtAndTstReqNo(
        tstReqDt,
        String(tstReqNo),
        { refCds, hstCd: 'HST_M', hstMemo: '추가등록항목 삭제' }
      )
      openAlert('추가등록항목', '삭제되었습니다.')
      setSelectedAddOnItems([])
      const tstCodes = selectedServices.map(service => service.tstCd)
      const refreshed = await fetchAddOnItemsUnion(tstReqDt, tstReqNo, tstCodes)
      setAddOnItems(refreshed.addOnItems)
      setAddOnItemsValues(refreshed.addOnItemsValues)
      setOriginalData(prev => ({
        ...prev,
        addOnItems: refreshed.addOnItems,
        addOnItemsValues: refreshed.addOnItemsValues,
      }))
    } catch (error: any) {
      console.error('Failed to delete additional items:', error)
      openAlert(
        '추가등록항목',
        `삭제에 실패했습니다: ${error.message || error}`
      )
    }
  }, [
    selectedTestRequest,
    selectedAddOnItems,
    selectedServices,
    fetchAddOnItemsUnion,
    openAlert,
  ])

  const AddOnItemsColumn = useMemo((): ColumnProps[] => {
    const existingRefCds = new Set(
      addOnItems.map(item => item.refCd).filter(Boolean)
    )
    const availableRefCdOptions = refCdOptions.filter(
      o => !existingRefCds.has(o.refCd)
    )

    return [
      {
        header: '추가항목명',
        field: 'refNm',
        sortable: true,
        bodyStyle: { textAlign: 'left' },
        body: (rowData: AdditionalInfo) => {
          if (!rowData.refCd) {
            return (
              <FormSelect
                name={rowData.refItemId}
                value=''
                onChange={(e: any) =>
                  handleSelectNewRefCd(rowData.refItemId, e.value)
                }
                options={availableRefCdOptions}
                optionLabel='refNm'
                optionValue='refCd'
                placeholder='참조항목 선택'
              />
            )
          }
          return (
            <span>
              {rowData.refNm}
              {rowData.estlYn && <span className='ml-1 text-red-500'>*</span>}
            </span>
          )
        },
      },
      {
        header: '참조값',
        field: 'value',
        sortable: true,
        bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
        body: (rowData: AdditionalInfo) => {
          if (!rowData.refCd) {
            return (
              <span className='text-gray-400'>참조항목을 먼저 선택하세요</span>
            )
          }
          return (
            <RefItemInputCell
              rowData={rowData}
              externalValue={addOnItemsValues[rowData.refItemId]}
              onValueChange={handleAddOnItemValueChangeCb}
              patientKey={patientKey}
            />
          )
        },
      },
    ]
  }, [
    addOnItems,
    addOnItemsValues,
    refCdOptions,
    handleAddOnItemValueChangeCb,
    handleSelectNewRefCd,
    patientKey,
  ])

  // 의뢰지/동의서 컬럼 (조회 전용)
  //
  // 변경 사항
  //   - 체크박스 컬럼 제거: 선택은 삭제용이었고 이제 삭제하지 않는다
  //   - 구분 드롭다운 -> 읽기 전용 텍스트: 서류 유형은 LIMS 가 정한 값이다
  //   - 등록자 -> 매핑자/등록일시: 파일을 올린 사람이 아니라 LIMS 에서 매핑한 사람이다
  //   - 행 클릭 또는 [보기] 로 우측 플로팅 뷰어를 연다
  const fileColumns: ColumnProps[] = [
    {
      header: '구분',
      field: 'docDivCd',
      style: { width: '110px' },
      body: (row: PatientDocRow) =>
        row.docDivNm ??
        getSystemCodeName('TST_REQ_DOC', row.docDivCd) ??
        row.docDivCd,
    },
    {
      header: '연번',
      field: 'docSeq',
      style: { width: '60px', textAlign: 'center' },
    },
    {
      header: '파일명',
      field: 'orgFileName',
    },
    {
      header: '등록일시',
      field: 'createDtime',
      style: { width: '150px' },
      body: (row: PatientDocRow) =>
        row.createDtime
          ? dayjs(row.createDtime).format('YYYY-MM-DD HH:mm:ss')
          : '',
    },
    {
      header: '보기',
      style: { width: '110px', textAlign: 'center' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: (row: PatientDocRow) => (
        <span className='flex items-center justify-center gap-1'>
          {/*
            아이콘은 SVG 자식으로 넣는다. icon prop 방식은 빈 라벨 슬롯이
            gap 을 차지해 아이콘이 밀리고 outlined 색상도 안 따라온다.
          */}
          <Button
            aria-label='보기'
            outlined
            severity='success'
            size='small'
            type='button'
            onClick={() => openViewer(row)}
          >
            <IconFile size={14} />
          </Button>
          <Button
            aria-label='다운로드'
            disabled={downloadingId === row.tstDocId}
            loading={downloadingId === row.tstDocId}
            outlined
            severity='info'
            size='small'
            type='button'
            onClick={() => downloadDocument(row)}
          >
            <IconDownload size={14} />
          </Button>
        </span>
      ),
    },
  ]

  //수진자 리스트 컬럼
  const patientListColumn: ColumnProps[] = useMemo(
    () => [
      {
        header: '의뢰일자',
        field: 'tstReqDt',
        sortable: true,
      },
      {
        header: '의뢰번호',
        field: 'tstReqNo',
        sortable: true,
      },
      {
        header: '수진자명',
        field: 'patNm',
        sortable: true,
      },
      {
        header: '직접거래처',
        field: 'directAcctNm', // directAcctCd backend 치환
      },
      {
        header: '재수탁거래처',
        field: 'custNm', // custCd backend 치환
      },
      {
        header: '생년월일',
        field: 'patBday',
        sortable: true,
      },
      {
        header: '차트번호',
        field: 'hospChartNo',
        sortable: true,
      },
      {
        header: '등록일시',
        field: 'createDtime',
        sortable: true,
        body: (rowData: TestRequestPatientResponse) =>
          rowData.createDtime
            ? dayjs(rowData.createDtime).format('YYYY-MM-DD HH:mm:ss')
            : '',
      },
      {
        header: '상태',
        field: 'tstReqStatCd',
        body: rowData => {
          const statusCode = rowData.tstReqStatCd
          const statusOption = rqstOptions.find(
            option => option.value === statusCode
          )
          return statusOption ? statusOption.label : statusCode
        },
      },
    ],
    [rqstOptions]
  )

  // handleSaveFilesStandalone 은 제거했다.
  // 의뢰지/동의서 보관 주체가 LIMS(S3)로 넘어가 ARIS 에서 파일을 저장하지 않는다.
  // 저장 경로를 남겨두면 버튼만 지워도 다른 트리거로 업로드가 일어날 수 있다.

  const selectedCustomer = patientInfoCustOptions.find(
    opt => opt.value === patientInfo.custCd
  )
  // 수정 모드 판단 (기존 검사의뢰 수정 중인지 여부)
  const isEditMode = !!selectedTestRequest?.patientId

  return {
    pageTitle,
    // 검색 폼 관련
    values,
    handleChange,
    submitForm,
    searchParam,
    handleReset,
    SearchTopBtns,
    handleDateChange,
    salesOfficeOptions,
    gdOptions,
    rqdvOptions,
    lgOptions,

    //고객 조회
    searchFormCustDisplay,
    handleOpenSearchFormCustomerSearchDlg,
    testRequestService,

    // 수진자 정보
    patientInfo,
    handlePatientInfoChange,
    patientInfoCustOptions,
    isLoadingCustomers,
    isLoadingBranches,
    isLoadingDepts,
    deptBusinessOptions: deptBusinessOptions,
    deptCdOptions,
    handleDeptBusinessChange: handleDeptBusinessChange,
    handleOpenCustomerSearchDlg,
    selectedTestRequest,
    setSelectedTestRequest,
    filteredTstServiceData,
    serviceSearchTerm,
    setServiceSearchTerm,
    selectedServices,
    handleServiceRowDoubleClick,
    selectedServiceRows,
    selectedItemsInServiceList,
    handleServiceListSelectionChange,
    handleDeleteSelectedServices,
    checkedPatients,
    handlePatientSelectionChange,
    localCheckedPatients,
    handlePatientInfoInitialize,
    tstReqNoParts,
    handleTstReqNoChange,
    addOnItemsValues,
    handleAddOnItemValueChange,
    handleAddOnItemAdd,
    handleSaveAddOnItems,
    handleDeleteAddOnItems,
    selectedAddOnItems,
    setSelectedAddOnItems,
    handleConfirmRequest,
    deptUsers,

    //컬럼
    dtColumns,
    ServiceListColumn,
    tstColumns,
    addOnItems,
    AddOnItemsColumn,
    fileColumns,
    patientListColumn,

    // 의뢰지/동의서 (조회 전용)
    documents,
    downloadDocument,
    downloadingId,
    viewerDocs,
    viewerIndex,
    openViewer,
    closeViewer,

    // 체크박스 관련
    keepFieldsOnNew,
    setKeepFieldsOnNew,

    // 수정 모드 여부
    isEditMode,

    // 바코드 범위
    barcodeRange,
    isServiceItemSelectable,
  }
}
