import {
  ChargeApproveResponse,
  ChargeResponse, // Import ChargeApproveResponse
  ChargeSearchParam,
} from '@/core/dto/customer/charge.dto'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import chargeService from '@/core/services/customer/charge.service'
import customerService from '@/core/services/customer/customer.service'
import { handleIdNmAutoCompleteChange } from '@/hooks/shared/autoCompleteFieldHandlers'
import { usePageManagement } from '@/hooks/shared/usePageManagement'
import { useSearchForm } from '@/hooks/shared/useSearchForm'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { getMessages } from '@utils/shared/common.utils'
import { formatDateToYmd } from '@utils/shared/date.utils'
import dayjs from 'dayjs'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

const initialSearchValues: ChargeSearchParam = {
  bzoffiCd: '',
  custCd: '',
  custNm: '',
  custCdNm: '',
  tstCd: '',
  lastApprStatCd: '',
  includeHistory: false,
  useYn: true,
  dateSearchType: 'start',
  startDt: null,
  endDt: null,
  empUserId: '',
  empUserNm: '',
  empUserIdNm: '',
  myApproval: false,
}

const allOption = { label: '전체', value: '' }

export const useChargeApproveManagement = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: ChargeSearchParam
    searchParam: ChargeSearchParam
    custCdNmDisplay: string
    empUserIdNmDisplay: string
    tstCdNmDisplay: string
  }>({ version: 1 })

  const { pageTitle } = usePageManagement('고객수가 승인관리')
  const [selectedCharge, setSelectedCharge] =
    useState<ChargeApproveResponse | null>(null)
  const [selectedRowId, setSelectedRowId] = useState<string | undefined>(
    undefined
  )
  const [salesOfficeOptions, setSalesOfficeOptions] = useState<any[]>([])
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [empUserIdNmDisplay, setEmpUserIdNmDisplay] = useState('')
  const [tstCdNmDisplay, setTstCdNmDisplay] = useState('')
  const chargeApproveDetailDlg = useDialog(DialogType.ChargeApproveDetailDlg)
  const chargeApproveHistoryDlg = useDialog(DialogType.ChargeApproveHistoryDlg)
  const chargeApproveDlg = useDialog(DialogType.ChargeApproveDlg)
  const { openConfirm, openAlert } = useDialog(DialogType.CustomDlg)

  // 테이블 새로고침용 timestamp
  const [refreshTimestamp, setRefreshTimestamp] = useState<number>(Date.now())

  // 테이블 새로고침 함수
  const refreshTable = useCallback(() => {
    setRefreshTimestamp(Date.now())
  }, [])

  // 액션 로딩 상태
  const [isRequestingApproval, setIsRequestingApproval] = useState(false)
  const [isApproving, setIsApproving] = useState(false)
  const [isRejecting, setIsRejecting] = useState(false)
  const [isDeleting, setIsDeleting] = useState(false)

  const { getSystemCodeName, useCodeOptions } = useSystemCode(['LAST', 'CRCY'])
  const approvalStatusOptions = [allOption, ...useCodeOptions('LAST')]

  const {
    searchParam,
    values,
    handleChange: formikHandleChange,
    handleReset,
    submitForm,
    formik,
    setValues,
    setSearchParams,
  } = useSearchForm(initialSearchValues, () => {})

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setValues(draft.values)
      setSearchParams(draft.searchParam)
      setCustCdNmDisplay(draft.custCdNmDisplay)
      setEmpUserIdNmDisplay(draft.empUserIdNmDisplay)
      setTstCdNmDisplay(draft.tstCdNmDisplay)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values,
      searchParam,
      custCdNmDisplay,
      empUserIdNmDisplay,
      tstCdNmDisplay,
    })
  }, [
    values,
    searchParam,
    custCdNmDisplay,
    empUserIdNmDisplay,
    tstCdNmDisplay,
    saveDraft,
  ])

  const handleChange = useCallback(
    (
      e:
        | React.ChangeEvent<HTMLInputElement>
        | { target: { name: string; value: any } }
    ) => {
      if (e.target.value instanceof Date) {
        const formattedDate = formatDateToYmd(e.target.value)
        formik.setFieldValue(e.target.name, formattedDate)
      } else {
        formikHandleChange(e as React.ChangeEvent<HTMLInputElement>)
      }
    },
    [formik, formikHandleChange]
  )

  const custCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      handleIdNmAutoCompleteChange(e, {
        setDisplay: setCustCdNmDisplay,
        setFieldValue: formik.setFieldValue,
        idField: 'custCd',
        nmField: 'custNm',
        keywordField: 'custCdNm',
      })
    },
    [formik]
  )

  const empUserIdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      handleIdNmAutoCompleteChange(e, {
        setDisplay: setEmpUserIdNmDisplay,
        setFieldValue: formik.setFieldValue,
        idField: 'empUserId',
        nmField: 'empUserNm',
        keywordField: 'empUserIdNm',
      })
    },
    [formik]
  )

  const tstCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setTstCdNmDisplay(`${e.selectedItem.tstCd} - ${e.selectedItem.tstNm}`)
        formik.setFieldValue('tstCd', e.selectedItem.tstCd)
      } else {
        setTstCdNmDisplay(e.value)
        formik.setFieldValue('tstCd', e.value)
      }
    },
    [formik]
  )

  const handleInitializeSearch = useCallback(() => {
    handleReset()
    setCustCdNmDisplay('')
    setEmpUserIdNmDisplay('')
    setTstCdNmDisplay('')
  }, [handleReset])

  // Row 클릭 핸들러
  const handleRowClick = useCallback(
    (e: { data: any; originalEvent?: any }) => {
      const chargeData = e.data as ChargeResponse
      setSelectedCharge(chargeData)
      setSelectedRowId(chargeData.custChargeId)
    },
    []
  )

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
        setSalesOfficeOptions([allOption, ...options])
      } catch (error) {
        console.error('Failed to fetch sales offices:', error)
        setSalesOfficeOptions([allOption])
      }
    }
    fetchSalesOffices()
  }, [])

  // ===========================================================================
  // 다이얼로그 핸들러 (신규등록, 수정)
  // ===========================================================================

  // 신규등록 버튼 클릭 핸들러
  const handleAddClick = useCallback(() => {
    chargeApproveDetailDlg.openDialog({
      actions: { onSuccess: refreshTable },
    })
  }, [chargeApproveDetailDlg, refreshTable])

  // 수정 버튼 클릭 핸들러
  const handleEditClick = useCallback(() => {
    if (!selectedCharge) {
      openAlert('알림', '수정할 항목을 선택해주세요.')
      return
    }
    chargeApproveDetailDlg.openDialog({
      dialogKind: 'modify',
      data: { custChargeId: selectedCharge.custChargeId },
      actions: { onSuccess: refreshTable },
    })
  }, [selectedCharge, chargeApproveDetailDlg, openAlert, refreshTable])

  // 승인이력 버튼 클릭 핸들러
  const handleHistoryClick = useCallback(() => {
    if (!selectedCharge) {
      openAlert('알림', '승인이력을 조회할 항목을 선택해주세요.')
      return
    }
    if (!selectedCharge.apprInfoNo) {
      openAlert('알림', '결재정보가 없습니다.')
      return
    }
    chargeApproveHistoryDlg.openDialog({
      data: { apprInfoNo: selectedCharge.apprInfoNo },
    })
  }, [selectedCharge, chargeApproveHistoryDlg, openAlert])

  // ===========================================================================
  // 승인 로직
  // ===========================================================================

  // 승인 처리 (다이얼로그에서 호출)
  const handleApproveCharge = useCallback(
    async (apprMemo?: string) => {
      if (!selectedCharge?.custChargeId) {
        openAlert('알림', '승인할 고객수가를 선택해주세요.')
        return
      }
      setIsApproving(true)
      try {
        await chargeService.approveCharge({
          custChargeId: selectedCharge.custChargeId,
          apprMemo,
        })

        // 수가 불일치 의뢰 건수 확인
        let mismatchMsg = ''
        try {
          const { data: count } = await chargeService.getChargeMismatchCount({
            custCd: selectedCharge.custCd,
            tstCd: selectedCharge.tstCd,
            startDt: selectedCharge.applyStartDt,
            endDt: selectedCharge.applyEndDt,
            currentCharge: selectedCharge.specialCharge,
          })
          if (count > 0) {
            mismatchMsg = `\n\n※ 적용기간 내 금액 적용되지 않은 의뢰 ${count}건 있습니다.`
          }
        } catch {
          // 실패 시 무시 - 승인은 이미 성공
        }

        chargeApproveDlg.closeDialog()
        setSelectedCharge(null)
        setSelectedRowId(undefined)
        openAlert('성공', `승인 처리되었습니다.${mismatchMsg}`)
        await formik.setFieldValue('_t', Date.now())
        submitForm() // 목록 새로고침
      } catch (error: any) {
        const errorMessage = error?.response?.data?.detail || getMessages(error)
        openAlert('오류', `승인 요청 실패: ${errorMessage}`)
      } finally {
        setIsApproving(false)
      }
    },
    [selectedCharge, submitForm, openAlert, chargeApproveDlg]
  )

  // 반려 처리 (다이얼로그에서 호출)
  const handleRejectCharge = useCallback(async () => {
    if (!selectedCharge?.custChargeId) {
      openAlert('알림', '반려할 고객수가를 선택해주세요.')
      return
    }

    openConfirm(
      '반려',
      '선택한 고객수가를 반려 처리하시겠습니까?\n(반려 시 데이터가 삭제됩니다.)',
      async () => {
        setIsRejecting(true)
        try {
          await chargeService.rejectCharge(selectedCharge.custChargeId)
          chargeApproveDlg.closeDialog()
          setSelectedCharge(null)
          setSelectedRowId(undefined)
          openAlert('성공', '반려 처리되었습니다.')
          await formik.setFieldValue('_t', Date.now())
          submitForm() // 목록 새로고침
        } catch (error: any) {
          const errorMessage =
            error?.response?.data?.detail || getMessages(error)
          openAlert('오류', `반려 요청 실패: ${errorMessage}`)
        } finally {
          setIsRejecting(false)
        }
      }
    )
  }, [selectedCharge, submitForm, openAlert, openConfirm, chargeApproveDlg])

  // 승인 다이얼로그 열기
  const handleOpenApproveDialog = useCallback(() => {
    if (!selectedCharge?.custChargeId) {
      openAlert('알림', '승인할 고객수가를 선택해주세요.')
      return
    }
    if (selectedCharge.lastApprStatCd !== 'LAST_I') {
      openAlert('알림', '결재중인 수가만 승인할 수 있습니다.')
      return
    }
    chargeApproveDlg.openDialog({
      data: { custChargeId: selectedCharge.custChargeId },
      actions: {
        onApprove: handleApproveCharge,
        onReject: handleRejectCharge,
      },
    })
  }, [
    selectedCharge,
    openAlert,
    chargeApproveDlg,
    handleApproveCharge,
    handleRejectCharge,
  ])

  // 삭제 (임시저장 상태에서만 사용)
  const handleDeleteCharge = useCallback(async () => {
    if (!selectedCharge?.custChargeId) {
      openAlert('알림', '삭제할 고객수가를 선택해주세요.')
      return
    }

    openConfirm('삭제', '선택한 고객수가를 삭제하시겠습니까?', async () => {
      setIsDeleting(true)
      try {
        await chargeService.removeCharge(selectedCharge.custChargeId)
        setSelectedCharge(null)
        setSelectedRowId(undefined)
        openAlert('성공', '삭제 처리되었습니다.')
        await formik.setFieldValue('_t', Date.now())
        submitForm() // 목록 새로고침
      } catch (error: any) {
        const errorMessage = error?.response?.data?.detail || getMessages(error)
        openAlert('오류', `삭제 요청 실패: ${errorMessage}`)
      } finally {
        setIsDeleting(false)
      }
    })
  }, [selectedCharge, submitForm, openAlert, openConfirm])

  const canRequestApproval = useMemo(() => {
    // 임시저장 상태이고, 현재 사용자 직책이 팀원 또는 파트장
    return (
      selectedCharge?.lastApprStatCd === 'LAST_T'
      // && ['JP_TM', 'JP_PM'].includes(currentUserJbpoCd) // 권한 체크는 백엔드에서 수행
    )
  }, [selectedCharge])

  const canDelete = useMemo(() => {
    // LAST_T: 생성자만 삭제 가능
    // LAST_I: 팀장 이상만 가능 (본인이 승인한 건 제외)
    // LAST_C: 아무도 삭제 불가
    if (!selectedCharge) return false

    if (selectedCharge.lastApprStatCd === 'LAST_T') {
      // return ['JP_TM', 'JP_PM'].includes(currentUserJbpoCd)
      // 권한 체크는 백엔드에서 수행
      return true
    }
    if (selectedCharge.lastApprStatCd === 'LAST_I') {
      // return !['JP_TM', 'JP_PM'].includes(currentUserJbpoCd) // 결재중은 팀장 이상만 가능
      // 권한 체크는 백엔드에서 수행
      return false // 반려 기능은 별도의 로직으로 처리되므로, 삭제는 불가 (임시)
    }
    return false // 결재 완료는 삭제 불가
  }, [selectedCharge])

  const dtColumns: EditorColumnProps[] = useMemo(
    () => [
      { header: '고객코드', field: 'custCd' },
      { header: '고객명', field: 'custNm' },
      // { header: '영업소', field: 'bzoffiNm' }, // bzoffiNm은 ChargeApproveResponse에 직접 없음
      { header: '검사코드', field: 'tstCd' },
      { header: '검사명', field: 'tstNm' },
      { header: '시작일자', field: 'applyStartDt' },
      { header: '종료일자', field: 'applyEndDt' },
      {
        header: '통화',
        field: 'crcyCd',
        body: (rowData: ChargeApproveResponse) =>
          getSystemCodeName('CRCY', rowData.crcyCd),
      },
      {
        header: '공급가액',
        field: 'supval',
        body: (rowData: ChargeApproveResponse) =>
          rowData.supval?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '부가세',
        field: 'addtax',
        body: (rowData: ChargeApproveResponse) =>
          rowData.addtax?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '특별수가',
        field: 'specialCharge',
        body: (rowData: ChargeApproveResponse) =>
          rowData.specialCharge?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '승인상태',
        field: 'lastApprStatCd',
        body: (rowData: ChargeApproveResponse) =>
          getSystemCodeName('LAST', rowData.lastApprStatCd),
      },
      { header: '승인요청자', field: 'apprSubmsEmpNo' }, // ChargeApproveResponse에 있음
      {
        header: '승인요청일',
        field: 'apprSubmsDtime',
        body: (rowData: ChargeApproveResponse) => {
          return rowData.apprSubmsDtime
            ? rowData.apprSubmsDtime.split('T')[0]
            : ''
        },
      },
    ],
    [getSystemCodeName]
  )

  return {
    pageTitle,
    searchParam,
    values,
    dtColumns,
    salesOfficeOptions,
    approvalStatusOptions,
    selectedCharge,
    custCdNmDisplay,
    empUserIdNmDisplay,
    tstCdNmDisplay,
    handleChange,
    custCdNmAutoCompleteHandleChange,
    empUserIdNmAutoCompleteHandleChange,
    tstCdNmAutoCompleteHandleChange,
    handleInitializeSearch,
    submitForm,
    setSelectedCharge,
    selectedRowId,
    handleRowClick,
    refreshTimestamp,

    // Dialog Actions
    handleAddClick,
    handleEditClick,
    handleHistoryClick,

    // Approval Actions
    handleOpenApproveDialog,
    handleApproveCharge,
    handleRejectCharge,
    handleDeleteCharge,

    // Loading States
    isRequestingApproval,
    isApproving,
    isRejecting,
    isDeleting,

    // Permission States
    canRequestApproval,
    // canApprove, // canApprove는 selectedCharge?.canApproveThisItem으로 대체
    canDelete,
  }
}
