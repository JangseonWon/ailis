// ID - RECP_FREETEST_REG
import { TstItemListSearchParam } from '@/core/dto/tst/testRequest.dto'
import amtChangeService from '@/core/services/tst/amtChange.service'
import testRequestService from '@/core/services/tst/testRequest.service'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormText,
  FormTextarea,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose, IconSearch } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { formatKrwAmount, getMessages } from '@utils/shared/common.utils'
import { TwDivLine, TwDlgBodyInner, TwGridBox } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { confirmDialog } from 'primereact/confirmdialog'
import { Dialog } from 'primereact/dialog'
import React, { useCallback, useEffect, useMemo, useRef, useState } from 'react'

// 검색 폼 초기값 (Date 객체 사용)
const getInitialSearchValues = () => ({
  startTstReqDt: dayjs().subtract(7, 'day').toDate(),
  endTstReqDt: dayjs().toDate(),
  startTstReqNo: '' as string,
  endTstReqNo: '' as string,
})

// 날짜를 YYYY-MM-DD 형식으로 변환
const formatDateToString = (date: Date | null): string | null => {
  if (!date) return null
  return dayjs(date).format('YYYY-MM-DD')
}

// 금액 수정이 허용되는 유일한 사유 대분류 (금액변경)
const AMT_EDITABLE_REASON_CD = 'CCRS_60'

// 결재 요청은 되돌릴 수 없으므로 실행 전 확인 필요
const requestApprovalConfirmProps = {
  header: '결재 요청',
  message: '결재 요청을 진행하시겠습니까?\n요청 후에는 취소할 수 없습니다.',
  icon: 'pi pi-exclamation-triangle',
  acceptLabel: '예',
  rejectLabel: '아니오',
  rejectClassName:
    '!border-secondary !bg-transparent !text-secondary hover:!bg-transparent',
}

export default function TestDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.TestDetailDlg)

  const { openAlert } = useDialog(DialogType.CustomDlg)

  const relatedRequestDialog = useDialog(DialogType.RequestSearchDlg)

  // 모드: 'new' | 'edit' | 'direct'
  // ref로 유지 — closeDialog() 호출 시 dialogData가 먼저 클리어되어 닫힘 애니메이션 중
  // mode가 'new'로 돌아가며 상단 영역이 잔상으로 나타나는 현상을 방지
  const modeRef = useRef<string>('new')
  if (dialogData?.mode) modeRef.current = dialogData.mode
  const mode = modeRef.current
  const editAmtChgId = dialogData?.amtChgId

  // 로그인 사용자 정보
  const { authEmployee } = useAuthUserStore()
  const applicantDisplay = authEmployee
    ? `${authEmployee.adminName}(${authEmployee.deptNm})`
    : ''
  const todayDisplay = dayjs().format('YYYY-MM-DD')

  // 공통코드 (CCRS - 사유코드, RQST - 의뢰단계)
  const systemCodeArgs = useMemo(() => ['CCRS', 'RQST'], [])
  const { systemCodes, getSystemCodeName } = useSystemCode(systemCodeArgs)

  // 사유코드 상태
  const [reasonLevel1Cd, setReasonLevel1Cd] = useState<string | null>(null)
  const [priceChangeCd, setPriceChangeCd] = useState<string | null>(null)

  // 금액변경 사유일 때만 변경수가/변경공급가액/변경부가세액 수정 가능
  const isAmtEditable = reasonLevel1Cd === AMT_EDITABLE_REASON_CD

  // 선택된 의뢰 상태
  const [selectedTstReqDt, setSelectedTstReqDt] = useState<string | null>(null)
  const [selectedTstReqNo, setSelectedTstReqNo] = useState<string | null>(null)
  const [selectedTstCd, setSelectedTstCd] = useState<string | null>(null)
  const [selectedTstNm, setSelectedTstNm] = useState<string | null>(null)
  const [selectedTstItemId, setSelectedTstItemId] = useState<string | null>(
    null
  )

  // preFilledSearch 후 자동 선택 플래그 및 대상 tstCd
  const shouldAutoSelectRef = useRef(false)
  const autoSelectTstCdRef = useRef<string | null>(null)

  // Before 값 (청구수가, 공급가액, 부가세액 - disabled)
  const [beforeChangePrice, setBeforeChangePrice] = useState<number | null>(
    null
  )
  const [beforeSupval, setBeforeSupval] = useState<number | null>(null)
  const [beforeAddtax, setBeforeAddtax] = useState<number | null>(null)

  // After 값 (변경수가, 변경공급가액, 변경부가세액 - input)
  const [afterChangePrice, setAfterChangePrice] = useState<string>('0')
  const [afterSupval, setAfterSupval] = useState<string>('0')
  const [afterAddtax, setAfterAddtax] = useState<string>('0')

  // 메모
  const [remark, setRemark] = useState<string>('')

  // 관련의뢰
  const [oldTstReqDt, setOldTstReqDt] = useState<Date | null>(null)
  const [oldTstReqNo, setOldTstReqNo] = useState<string>('')

  // 등록자 (데이터 수준 접근 제어)
  const [dataCreator, setDataCreator] = useState<string | null>(null)

  // 저장 중 상태
  const [isSaving, setIsSaving] = useState(false)
  // 결재 요청 중 상태
  const [isRequesting, setIsRequesting] = useState(false)
  // 저장된 amtChgId (신규 저장 후 결재요청에 사용)
  const [savedAmtChgId, setSavedAmtChgId] = useState<string | null>(null)
  // 데이터 변경 여부 (다이얼로그 닫을 때 목록 갱신용)
  const [hasDataChanged, setHasDataChanged] = useState(false)

  // 승인라인 상태
  type ApprovalLineInfo = {
    apprSeq: number
    apprPersonEmpNo: string
    deptNm?: string
    userNm?: string
    jbpoNm?: string
  }
  const [approvalLines, setApprovalLines] = useState<ApprovalLineInfo[]>([])
  const [isLoadingApprovalLine, setIsLoadingApprovalLine] = useState(false)

  // 사유코드 대분류 (depth=1, etc1='S' 시검 또는 'C' 취소)
  const reasonLevel1Options = useMemo(() => {
    const codes = systemCodes['CCRS'] || []
    const level1 = codes
      .filter(
        code => code.depth === 1 && (code.etc1 === 'S' || code.etc1 === 'C')
      )
      .sort((a, b) => a.sortOrder - b.sortOrder)
      .map(code => ({ label: code.cdNm, value: code.cd }))
    return level1
  }, [systemCodes])

  // 선택된 대분류의 etc1 값
  const selectedLevel1Etc1 = useMemo(() => {
    if (!reasonLevel1Cd) return null
    const codes = systemCodes['CCRS'] || []
    const selectedCode = codes.find(code => code.cd === reasonLevel1Cd)
    return selectedCode?.etc1 || null
  }, [systemCodes, reasonLevel1Cd])

  // 사유코드 상세 (depth=2, upCd=reasonLevel1Cd, etc1은 대분류와 동일)
  const reasonLevel2Options = useMemo(() => {
    if (!reasonLevel1Cd || !selectedLevel1Etc1) return []
    const codes = systemCodes['CCRS'] || []
    const level2 = codes
      .filter(
        code =>
          code.depth === 2 &&
          code.upCd === reasonLevel1Cd &&
          code.etc1 === selectedLevel1Etc1
      )
      .sort((a, b) => a.sortOrder - b.sortOrder)
      .map(code => ({ label: code.cdNm, value: code.cd }))
    return level2
  }, [systemCodes, reasonLevel1Cd, selectedLevel1Etc1])

  // 대분류 변경 핸들러
  const handleReasonLevel1Change = useCallback((e: any) => {
    setReasonLevel1Cd(e.target.value || null)
    setPriceChangeCd(null) // 상세 초기화
    // 사유 변경 시 변경금액 0원 초기화
    setAfterChangePrice('0')
    setAfterSupval('0')
    setAfterAddtax('0')
  }, [])

  // 상세 변경 핸들러
  const handlePriceChangeCdChange = useCallback((e: any) => {
    setPriceChangeCd(e.target.value || null)
  }, [])

  // 의뢰목록 클릭 핸들러
  const handleRequestRowClick = useCallback((e: { data: any }) => {
    const rowData = e.data
    setSelectedTstReqDt(rowData.tstReqDt || null)
    setSelectedTstReqNo(rowData.tstReqNo ? String(rowData.tstReqNo) : null)
    setSelectedTstCd(rowData.tstCd || null)
    setSelectedTstNm(rowData.tstNm || null)
    setSelectedTstItemId(rowData.tstItemId || null)
    // Before 값 설정 (기존 청구수가, 공급가액, 부가세액)
    setBeforeChangePrice(rowData.demandCharge ?? null)
    setBeforeSupval(rowData.supval ?? null)
    setBeforeAddtax(rowData.addtax ?? null)
  }, [])

  // 검색 폼 값
  const [searchValues, setSearchValues] = useState(getInitialSearchValues)

  // 검색 파라미터 (API 호출용) - null이면 API 호출 안함
  const [searchParam, setSearchParam] = useState<TstItemListSearchParam | null>(
    null
  )

  // 입력값 변경 핸들러
  const handleChange = useCallback((e: any) => {
    const { name, value } = e.target
    setSearchValues(prev => ({
      ...prev,
      [name]: value,
    }))
  }, [])

  // 검색 실행
  const handleSearch = useCallback(async () => {
    const param: TstItemListSearchParam = {
      startTstReqDt: formatDateToString(searchValues.startTstReqDt),
      endTstReqDt: formatDateToString(searchValues.endTstReqDt),
      startTstReqNo: searchValues.startTstReqNo
        ? Number(searchValues.startTstReqNo)
        : null,
      endTstReqNo: searchValues.endTstReqNo
        ? Number(searchValues.endTstReqNo)
        : null,
      deptCd: null,
      deptCds: [],
      custCdNm: null,
      custCd: null,
      custCds: [],
      patNm: null,
      hospChartNo: null,
      directAcctCd: null,
      directAcctNm: null,
      directAcctCdNm: null,
      creator: null,
      creatorNm: null,
      creatorIdNm: null,
      empUserId: null,
      empUserNm: null,
      empUserIdNm: null,
      salsTeamCd: null,
      reqDivCd: null,
      tstDeptCd: null,
      wrklstCds: [],
      tstCd: null,
      genomeRegNo: null,
    }
    setSearchParam(param)
  }, [searchValues])

  // 초기화
  const handleInitialize = useCallback(() => {
    setSearchValues(getInitialSearchValues())
    setSearchParam(null)
    setReasonLevel1Cd(null)
    setPriceChangeCd(null)
    setSelectedTstReqDt(null)
    setSelectedTstReqNo(null)
    setSelectedTstCd(null)
    setSelectedTstNm(null)
    setSelectedTstItemId(null)
    setBeforeChangePrice(null)
    setBeforeSupval(null)
    setBeforeAddtax(null)
    setAfterChangePrice('0')
    setAfterSupval('0')
    setAfterAddtax('0')
    setRemark('')
    setOldTstReqDt(null)
    setOldTstReqNo('')
    setApprovalLines([])
    setSavedAmtChgId(null)
    setHasDataChanged(false)
    setDataCreator(null)
  }, [])

  // 다이얼로그 열릴 때 자동 조회
  useEffect(() => {
    if (!isDialogShow) return

    if (dialogData?.preFilledSearch) {
      const { tstReqDt, tstReqNo, tstCd } = dialogData.preFilledSearch
      const date = dayjs(tstReqDt).toDate()
      shouldAutoSelectRef.current = true
      autoSelectTstCdRef.current = tstCd ?? null
      setSearchValues({
        startTstReqDt: date,
        endTstReqDt: date,
        startTstReqNo: String(tstReqNo),
        endTstReqNo: String(tstReqNo),
      })
      setSearchParam({
        startTstReqDt: tstReqDt,
        endTstReqDt: tstReqDt,
        startTstReqNo: tstReqNo,
        endTstReqNo: tstReqNo,
        deptCd: null,
        deptCds: [],
        custCdNm: null,
        custCd: null,
        custCds: [],
        patNm: null,
        hospChartNo: null,
        directAcctCd: null,
        directAcctNm: null,
        directAcctCdNm: null,
        creator: null,
        creatorNm: null,
        creatorIdNm: null,
        empUserId: null,
        empUserNm: null,
        empUserIdNm: null,
        salsTeamCd: null,
        reqDivCd: null,
        tstDeptCd: null,
        wrklstCds: [],
        tstCd: null,
        genomeRegNo: null,
      })
    } else if (mode === 'direct' && dialogData?.selectedRow) {
      const row = dialogData.selectedRow
      setSelectedTstReqDt(row.tstReqDt ?? null)
      setSelectedTstReqNo(row.tstReqNo ? String(row.tstReqNo) : null)
      setSelectedTstCd(row.tstCd ?? null)
      setSelectedTstNm(row.tstNm ?? null)
      setSelectedTstItemId(row.tstItemId ?? null)
      setBeforeChangePrice(row.demandCharge ?? null)
      setBeforeSupval(row.supval ?? null)
      setBeforeAddtax(row.addtax ?? null)
    } else {
      handleSearch()
    }
  }, [isDialogShow])

  // edit 모드일 때 기존 데이터 로드
  useEffect(() => {
    if (!isDialogShow || mode !== 'edit' || !editAmtChgId) return

    const loadDetail = async () => {
      try {
        const response = await amtChangeService.getAmtChangeDetail(editAmtChgId)
        const data = response.data

        setSelectedTstReqDt(data.tstReqDt)
        setSelectedTstReqNo(String(data.tstReqNo))
        setSelectedTstCd(data.tstCd)
        setSelectedTstNm(data.tstNm ?? null)
        setBeforeChangePrice(data.beforeChangePrice ?? null)
        setBeforeSupval(data.beforeSupval ?? null)
        setBeforeAddtax(data.beforeAddtax ?? null)
        setAfterChangePrice(
          data.afterChangePrice != null ? String(data.afterChangePrice) : '0'
        )
        setAfterSupval(
          data.afterSupval != null ? String(data.afterSupval) : '0'
        )
        setAfterAddtax(
          data.afterAddtax != null ? String(data.afterAddtax) : '0'
        )
        setRemark(data.remark || '')
        setOldTstReqDt(data.oldTstReqDt ? new Date(data.oldTstReqDt) : null)
        setOldTstReqNo(data.oldTstReqNo ? String(data.oldTstReqNo) : '')
        setDataCreator(data.creator ?? null)

        // priceChangeCd에서 대분류 찾기
        if (data.priceChangeCd) {
          const codes = systemCodes['CCRS'] || []
          const selectedCode = codes.find(
            code => code.cd === data.priceChangeCd
          )
          if (selectedCode && selectedCode.upCd) {
            setReasonLevel1Cd(selectedCode.upCd)
          }
          setPriceChangeCd(data.priceChangeCd)
        }
      } catch (error) {
        console.error('Failed to load detail:', error)
        openAlert('오류', '상세 정보를 불러오는데 실패했습니다.')
      }
    }

    loadDetail()
  }, [isDialogShow, mode, editAmtChgId, systemCodes])

  // 저장 핸들러
  const handleSave = useCallback(async () => {
    // edit 모드에서는 의뢰 선택 필요 없음 (이미 설정됨)
    if (mode === 'new' || mode === 'direct') {
      if (!selectedTstReqDt || !selectedTstReqNo || !selectedTstCd) {
        openAlert('알림', '의뢰를 선택해주세요.')
        return
      }
    }
    if (!priceChangeCd) {
      openAlert('알림', '사유코드를 선택해주세요.')
      return
    }
    if (!afterChangePrice && afterChangePrice !== '0') {
      openAlert('알림', '변경수가를 입력해주세요.')
      return
    }
    if (!afterSupval && afterSupval !== '0') {
      openAlert('알림', '변경공급가액을 입력해주세요.')
      return
    }
    if (!afterAddtax && afterAddtax !== '0') {
      openAlert('알림', '변경부가세액을 입력해주세요.')
      return
    }

    setIsSaving(true)
    try {
      if (mode === 'edit' && editAmtChgId) {
        // 수정
        await amtChangeService.updateAmtChange(editAmtChgId, {
          beforeChangePrice: beforeChangePrice,
          afterChangePrice: afterChangePrice ? Number(afterChangePrice) : null,
          priceChangeCd: priceChangeCd,
          oldTstReqDt: oldTstReqDt
            ? dayjs(oldTstReqDt).format('YYYY-MM-DD')
            : null,
          oldTstReqNo: oldTstReqNo ? Number(oldTstReqNo) : null,
          remark: remark || null,
          beforeSupval: beforeSupval,
          beforeAddtax: beforeAddtax,
          afterSupval: afterSupval ? Number(afterSupval) : null,
          afterAddtax: afterAddtax ? Number(afterAddtax) : null,
        })
        openAlert('알림', '수정되었습니다.')
        setHasDataChanged(true)
      } else {
        // 신규 등록
        const response = await amtChangeService.registerAmtChange({
          tstReqDt: selectedTstReqDt!,
          tstReqNo: Number(selectedTstReqNo),
          tstCd: selectedTstCd!,
          beforeChangePrice: beforeChangePrice,
          afterChangePrice: afterChangePrice ? Number(afterChangePrice) : null,
          priceChangeCd: priceChangeCd,
          oldTstReqDt: oldTstReqDt
            ? dayjs(oldTstReqDt).format('YYYY-MM-DD')
            : null,
          oldTstReqNo: oldTstReqNo ? Number(oldTstReqNo) : null,
          remark: remark || null,
          beforeSupval: beforeSupval,
          beforeAddtax: beforeAddtax,
          afterSupval: afterSupval ? Number(afterSupval) : null,
          afterAddtax: afterAddtax ? Number(afterAddtax) : null,
        })
        // 저장된 ID 저장 (결재요청에 사용)
        setSavedAmtChgId(response.data)
        setHasDataChanged(true)
        openAlert('알림', '저장되었습니다. 결재 요청을 진행할 수 있습니다.')
      }
      // 다이얼로그 유지 (결재요청 가능하도록)
    } catch (error: any) {
      const message = getMessages(error) || '저장에 실패했습니다.'
      openAlert('오류', message)
    } finally {
      setIsSaving(false)
    }
  }, [
    mode,
    editAmtChgId,
    selectedTstReqDt,
    selectedTstReqNo,
    selectedTstCd,
    priceChangeCd,
    beforeChangePrice,
    afterChangePrice,
    oldTstReqDt,
    oldTstReqNo,
    remark,
    beforeSupval,
    beforeAddtax,
    afterSupval,
    afterAddtax,
    handleInitialize,
    closeDialog,
    actionTrigger,
  ])

  // 결재 요청 핸들러
  const handleRequestApproval = useCallback(() => {
    // 수정 모드: editAmtChgId로 바로 결재 요청
    if (mode === 'edit' && editAmtChgId) {
      confirmDialog({
        ...requestApprovalConfirmProps,
        accept: async () => {
          setIsRequesting(true)
          try {
            await amtChangeService.requestApproval(editAmtChgId)
            openAlert('알림', '결재 요청이 완료되었습니다.')
            setHasDataChanged(true)
            handleInitialize()
            actionTrigger?.('refresh')
            closeDialog()
          } catch (error: any) {
            const message = getMessages(error) || '결재 요청에 실패했습니다.'
            openAlert('오류', message)
          } finally {
            setIsRequesting(false)
          }
        },
      })
      return
    }

    // 신규 모드: 이미 저장된 건이 있으면 바로 결재 요청
    if (savedAmtChgId) {
      confirmDialog({
        ...requestApprovalConfirmProps,
        accept: async () => {
          setIsRequesting(true)
          try {
            await amtChangeService.requestApproval(savedAmtChgId)
            openAlert('알림', '결재 요청이 완료되었습니다.')
            setHasDataChanged(true)
            handleInitialize()
            actionTrigger?.('refresh')
            closeDialog()
          } catch (error: any) {
            const message = getMessages(error) || '결재 요청에 실패했습니다.'
            openAlert('오류', message)
          } finally {
            setIsRequesting(false)
          }
        },
      })
      return
    }

    // 신규 모드 - 저장되지 않은 경우: 저장 후 결재 요청
    if (!selectedTstReqDt || !selectedTstReqNo || !selectedTstCd) {
      openAlert('알림', '의뢰를 선택해주세요.')
      return
    }
    if (!priceChangeCd) {
      openAlert('알림', '사유코드를 선택해주세요.')
      return
    }
    if (!afterChangePrice && afterChangePrice !== '0') {
      openAlert('알림', '변경수가를 입력해주세요.')
      return
    }
    if (!afterSupval && afterSupval !== '0') {
      openAlert('알림', '변경공급가액을 입력해주세요.')
      return
    }
    if (!afterAddtax && afterAddtax !== '0') {
      openAlert('알림', '변경부가세액을 입력해주세요.')
      return
    }

    confirmDialog({
      ...requestApprovalConfirmProps,
      accept: async () => {
        setIsRequesting(true)
        try {
          // 1. 먼저 저장 (LAST_T)
          const saveResponse = await amtChangeService.registerAmtChange({
            tstReqDt: selectedTstReqDt,
            tstReqNo: Number(selectedTstReqNo),
            tstCd: selectedTstCd,
            beforeChangePrice: beforeChangePrice,
            afterChangePrice: afterChangePrice
              ? Number(afterChangePrice)
              : null,
            priceChangeCd: priceChangeCd,
            oldTstReqDt: oldTstReqDt
              ? dayjs(oldTstReqDt).format('YYYY-MM-DD')
              : null,
            oldTstReqNo: oldTstReqNo ? Number(oldTstReqNo) : null,
            remark: remark || null,
            beforeSupval: beforeSupval,
            beforeAddtax: beforeAddtax,
            afterSupval: afterSupval ? Number(afterSupval) : null,
            afterAddtax: afterAddtax ? Number(afterAddtax) : null,
          })

          const amtChgId = saveResponse.data

          // 2. 결재 요청 (LAST_T → LAST_I)
          await amtChangeService.requestApproval(amtChgId)

          openAlert('알림', '결재 요청이 완료되었습니다.')
          setHasDataChanged(true)
          handleInitialize()
          actionTrigger?.('refresh')
          closeDialog()
        } catch (error: any) {
          const message = getMessages(error) || '결재 요청에 실패했습니다.'
          openAlert('오류', message)
        } finally {
          setIsRequesting(false)
        }
      },
    })
  }, [
    mode,
    editAmtChgId,
    savedAmtChgId,
    selectedTstReqDt,
    selectedTstReqNo,
    selectedTstCd,
    priceChangeCd,
    beforeChangePrice,
    afterChangePrice,
    oldTstReqDt,
    oldTstReqNo,
    remark,
    beforeSupval,
    beforeAddtax,
    afterSupval,
    afterAddtax,
    handleInitialize,
    closeDialog,
    actionTrigger,
  ])

  // 다이얼로그 열릴 때 승인라인 조회
  useEffect(() => {
    if (!isDialogShow || !authEmployee?.adminId) {
      setApprovalLines([])
      return
    }

    const fetchApprovalLine = async () => {
      setIsLoadingApprovalLine(true)
      try {
        // 시검 승인라인 조회 (APDC_ET)
        const response = await amtChangeService.getApprovalLine({
          userId: authEmployee.adminId,
          apprDocTypeCd: 'APDC_ET',
        })

        setApprovalLines(response.data || [])
      } catch (error) {
        console.error('Failed to fetch approval line:', error)
        setApprovalLines([])
      } finally {
        setIsLoadingApprovalLine(false)
      }
    }

    fetchApprovalLine()
  }, [isDialogShow, authEmployee?.adminId])

  const dtColumns: ColumnProps[] = [
    {
      header: '의뢰단계',
      field: 'reqStatCd',
      style: { width: '80px' },
      body: (rowData: any) => getSystemCodeName('RQST', rowData.reqStatCd),
    },
    {
      header: '의뢰일자',
      field: 'tstReqDt',
      style: { width: '100px' },
    },
    {
      header: '의뢰번호',
      field: 'tstReqNo',
      style: { width: '100px' },
    },
    {
      header: '수진자명',
      field: 'patNm',
      style: { width: '100px' },
    },
    {
      header: '검사코드',
      field: 'tstCd',
      style: { width: '100px' },
    },
    {
      header: '검사명',
      field: 'tstNm',
      style: { width: '150px' },
    },
    {
      header: '직접거래처',
      field: 'directAcctNm',
    },
    {
      header: '고객코드',
      field: 'custCd',
      style: { width: '100px' },
    },
    {
      header: '재수탁거래처',
      field: 'custNm',
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: '승인단계',
      field: 'apprSeq',
      style: { width: '80px' },
      bodyStyle: { textAlign: 'center' },
    },
    {
      header: '부서',
      field: 'deptNm',
      style: { width: '120px' },
    },
    {
      header: '승인자',
      field: 'userNm',
      style: { width: '100px' },
    },
    {
      header: '직책',
      field: 'jbpoNm',
      style: { width: '100px' },
    },
  ]

  const headerTemplate = mode === 'edit' ? '시검/취소 수정' : '시검/취소 신청'

  // new 모드: 항상 수정 가능
  // edit 모드: creator가 null(서버 미반환)이면 허용, 아니면 본인만 허용
  const canEdit =
    mode !== 'edit' ||
    dataCreator === null ||
    dataCreator === authEmployee?.adminId

  // 관련의뢰 검색 다이얼로그 열기
  const handleOpenRelatedRequestSearch = useCallback(() => {
    relatedRequestDialog.openDialog({
      actions: {
        onSelect: (rowData: any) => {
          setOldTstReqDt(rowData.tstReqDt ? new Date(rowData.tstReqDt) : null)
          setOldTstReqNo(rowData.tstReqNo ? String(rowData.tstReqNo) : '')
        },
      },
    })
  }, [relatedRequestDialog])

  // 다이얼로그 닫기 핸들러 (목록 갱신 포함)
  const handleClose = useCallback(() => {
    if (hasDataChanged) {
      actionTrigger?.('refresh')
    }
    handleInitialize()
    closeDialog()
  }, [hasDataChanged, actionTrigger, handleInitialize, closeDialog])

  const footerTemplate = (
    <div className='flex w-full justify-center gap-2 border-t border-gray-200 py-8'>
      <Button
        label='닫기'
        severity='danger'
        size='large'
        outlined
        onClick={handleClose}
      />
      <Button
        disabled={isSaving || (mode !== 'edit' && !!savedAmtChgId) || !canEdit}
        label={isSaving ? '저장 중...' : '저장'}
        severity='secondary'
        size='large'
        tooltip={!canEdit ? '사용 권한이 없습니다.' : undefined}
        tooltipOptions={{ position: 'top', showOnDisabled: true }}
        outlined
        onClick={handleSave}
      />
      <Button
        disabled={isRequesting || !canEdit}
        label={isRequesting ? '요청 중...' : '결재 요청'}
        size='large'
        tooltip={!canEdit ? '사용 권한이 없습니다.' : undefined}
        tooltipOptions={{ position: 'top', showOnDisabled: true }}
        onClick={handleRequestApproval}
      />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '80vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={handleClose}
    >
      {mode === 'new' && (
        <>
          <TwDlgBodyInner>
            <Form>
              <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
                <FormField label='의뢰일자'>
                  <FormDate
                    name='startTstReqDt'
                    value={searchValues.startTstReqDt}
                    onChange={handleChange}
                  />
                  ~
                  <FormDate
                    name='endTstReqDt'
                    value={searchValues.endTstReqDt}
                    onChange={handleChange}
                  />
                </FormField>
                <FormField label='의뢰번호'>
                  <FormInput
                    name='startTstReqNo'
                    value={searchValues.startTstReqNo}
                    onChange={handleChange}
                    type='number'
                  />
                  ~
                  <FormInput
                    name='endTstReqNo'
                    value={searchValues.endTstReqNo}
                    onChange={handleChange}
                    type='number'
                  />
                </FormField>
              </FormRow>
            </Form>
            <SearchFormBtns
              initialize={handleInitialize}
              submitForm={handleSearch}
            />
          </TwDlgBodyInner>
          <TwDivLine />
        </>
      )}
      <TwDlgBodyInner className='space-y-8'>
        {/* ApiDataTable s - 신규 모드에서만 의뢰목록 표시 */}
        {mode === 'new' && (
          <ApiDataTable
            api={
              searchParam ? testRequestService.getTstItemListPage : undefined
            }
            columns={dtColumns}
            dataKey='tstItemId'
            emptyMessage={customEmptyMessageThin()}
            params={searchParam}
            rows={10}
            selectionMode='single'
            selectedRowKey={selectedTstItemId ?? undefined}
            title='의뢰목록'
            isPaginator
            onRowClick={handleRequestRowClick}
            onValueChange={rows => {
              if (shouldAutoSelectRef.current && rows.length > 0) {
                shouldAutoSelectRef.current = false
                const targetTstCd = autoSelectTstCdRef.current
                autoSelectTstCdRef.current = null
                const target = targetTstCd
                  ? (rows.find((r: any) => r.tstCd === targetTstCd) ?? rows[0])
                  : rows[0]
                handleRequestRowClick({ data: target })
              }
            }}
          />
        )}
        {/* ApiDataTable e */}

        <div className='grid grid-cols-2 gap-8'>
          <TwGridBox>
            <Form>
              <FormRow dlClass='grid-cols-[120px_1fr]' rowType='custom'>
                <FormField label='의뢰번호' required>
                  <FormDate
                    value={selectedTstReqDt ? new Date(selectedTstReqDt) : null}
                    disabled
                  />
                  <FormInput value={selectedTstReqNo || ''} disabled />
                </FormField>
              </FormRow>
              <FormRow dlClass='grid-cols-[120px_1fr]' rowType='custom'>
                <FormField label='검사항목'>
                  <FormInput value={selectedTstCd || ''} disabled />
                  <FormInput value={selectedTstNm || ''} disabled />
                </FormField>
              </FormRow>
              <FormRow dlClass='grid-cols-[120px_1fr]' rowType='custom'>
                <FormField label='사유' required>
                  <FormSelect
                    name='reasonLevel1Cd'
                    optionLabel='label'
                    optionValue='value'
                    options={reasonLevel1Options}
                    placeholder='대분류 선택'
                    value={reasonLevel1Cd || ''}
                    onChange={handleReasonLevel1Change}
                  />
                  <FormSelect
                    disabled={!reasonLevel1Cd}
                    name='priceChangeCd'
                    optionLabel='label'
                    optionValue='value'
                    options={reasonLevel2Options}
                    placeholder='상세코드 선택'
                    value={priceChangeCd || ''}
                    onChange={handlePriceChangeCdChange}
                  />
                </FormField>
              </FormRow>
              <FormRow
                dlClass='grid-cols-[120px_1fr_120px_1fr]'
                rowType='custom'
              >
                <FormField label='청구수가'>
                  <FormInput
                    value={beforeChangePrice?.toLocaleString() || ''}
                    disabled
                  />
                </FormField>
                <FormField label='변경수가' required>
                  <FormInput
                    disabled={!isAmtEditable}
                    name='afterChangePrice'
                    inputMode='numeric'
                    value={formatKrwAmount(afterChangePrice)}
                    onChange={e => {
                      const raw = e.target.value.replace(/,/g, '')
                      setAfterChangePrice(raw)
                      // 변경수가 입력 시 공급가액/부가세액 자동 계산
                      if (raw) {
                        const numericValue = Number(raw)
                        const calculatedSupval = Math.floor(
                          (numericValue * 10) / 11
                        ) // 공급가액: 변경수가 * 10/11 버림
                        const calculatedAddtax = numericValue - calculatedSupval // 부가세: 변경수가 - 공급가액
                        setAfterSupval(String(calculatedSupval))
                        setAfterAddtax(String(calculatedAddtax))
                      } else {
                        setAfterSupval('0')
                        setAfterAddtax('0')
                      }
                    }}
                  />
                </FormField>
              </FormRow>
              <FormRow
                dlClass='grid-cols-[120px_1fr_120px_1fr]'
                rowType='custom'
              >
                <FormField label='공급가액'>
                  <FormInput
                    value={beforeSupval?.toLocaleString() || ''}
                    disabled
                  />
                </FormField>
                <FormField label='변경공급가액' required>
                  <FormInput
                    disabled={!isAmtEditable}
                    name='afterSupval'
                    inputMode='numeric'
                    value={formatKrwAmount(afterSupval)}
                    onChange={e =>
                      setAfterSupval(e.target.value.replace(/,/g, ''))
                    }
                  />
                </FormField>
              </FormRow>
              <FormRow
                dlClass='grid-cols-[120px_1fr_120px_1fr]'
                rowType='custom'
              >
                <FormField label='부가세액'>
                  <FormInput
                    value={beforeAddtax?.toLocaleString() || ''}
                    disabled
                  />
                </FormField>
                <FormField label='변경부가세액' required>
                  <FormInput
                    disabled={!isAmtEditable}
                    name='afterAddtax'
                    inputMode='numeric'
                    value={formatKrwAmount(afterAddtax)}
                    onChange={e =>
                      setAfterAddtax(e.target.value.replace(/,/g, ''))
                    }
                  />
                </FormField>
              </FormRow>
              <FormRow dlClass='grid-cols-[120px_1fr]' rowType='custom'>
                <FormField label='관련의뢰'>
                  <FormDate name='oldTstReqDt' value={oldTstReqDt} disabled />
                  <FormInput
                    name='oldTstReqNo'
                    placeholder='의뢰번호'
                    value={oldTstReqNo}
                    type='number'
                    disabled
                  />
                  <button
                    type='button'
                    onClick={handleOpenRelatedRequestSearch}
                  >
                    <IconSearch />
                  </button>
                </FormField>
              </FormRow>
              <FormRow dlClass='grid-cols-[120px_1fr]' rowType='custom'>
                <FormField label='메모'>
                  <FormTextarea
                    name='remark'
                    rows={3}
                    value={remark}
                    onChange={e => setRemark(e.target.value)}
                  />
                </FormField>
              </FormRow>
            </Form>
          </TwGridBox>

          <TwGridBox>
            <Form>
              <FormRow
                dlClass='grid-cols-[100px_1fr_100px_1fr]'
                rowType='custom'
              >
                <FormField label='신청자'>
                  <FormText>{applicantDisplay}</FormText>
                </FormField>
                <FormField label='신청일시'>
                  <FormText>{todayDisplay}</FormText>
                </FormField>
              </FormRow>
            </Form>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={approvalLines}
              columns={dtColumns2}
              dataKey='apprSeq'
              emptyMessage={customEmptyMessageThin()}
              loading={isLoadingApprovalLine}
              scrollHeight='148px'
              title='승인정보'
              isHideTotal
              scrollable
            />
            {/* ApiDataTable e */}
          </TwGridBox>
        </div>
      </TwDlgBodyInner>
    </Dialog>
  )
}
