import {
  DepartmentListSimpleResponse,
  DepartmentSimpleSearchParam,
} from '@/core/dto/system/department.dto'
import {
  AmtChangeResponse,
  AmtChangeSearchParam,
} from '@/core/dto/tst/amtChange.dto'
import departmentService from '@/core/services/system/department.service'
import amtChangeService from '@/core/services/tst/amtChange.service'
import { useSearchForm } from '@/hooks/shared/useSearchForm'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { usePageManagement } from '@hooks/shared/usePageManagement'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useMediumCateTstCd } from '@hooks/tst/testCate/useTstCate'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { getMessages } from '@utils/shared/common.utils'
import dayjs from 'dayjs'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

const initialSearchValues: AmtChangeSearchParam = {
  startReqDt: dayjs().subtract(1, 'month').format('YYYY-MM-DD'),
  endReqDt: dayjs().format('YYYY-MM-DD'),
  startCreateDt: null,
  endCreateDt: null,
  startReqNo: null,
  endReqNo: null,
  directAcctCd: null,
  directCdNm: null,
  custCd: null,
  custCdNm: null,
  tstCd: null,
  tstCdNm: null,
  lastApprStatCd: null,
  creator: null,
  creatorNm: null,
  creatorIdNm: null,
  patientNm: null,
  patientId: null,
  priceChangeCd: null,
  myApproval: false,
  tstLargeCateCd: null,
  tstMediumCateCd: null,
  deptCd: null,
}

export const useAmtChangeManagement = () => {
  const { pageTitle } = usePageManagement('시검/취소 신청 및 승인')
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: AmtChangeSearchParam
    searchParam: AmtChangeSearchParam
    directCdNmDisplay: string
    custCdNmDisplay: string
    tstCdNmDisplay: string
    creatorIdNmDisplay: string
    patientNmDisplay: string
    isAccrdToggle: boolean
    selectedLargeCd: string
  }>({ version: 1 })

  // 자동완성 표시값 상태
  const [directCdNmDisplay, setDirectCdNmDisplay] = useState('')
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [tstCdNmDisplay, setTstCdNmDisplay] = useState('')
  const [creatorIdNmDisplay, setCreatorIdNmDisplay] = useState('')
  const [patientNmDisplay, setPatientNmDisplay] = useState('')

  // 검색조건 펼치기/접기 상태 (기본값: 펼침)
  const [isAccrdToggle, setIsAccrdToggle] = useState(false)

  // 사유코드 대분류 상태 (depth=1)
  const [reasonLevel1Cd, setReasonLevel1Cd] = useState<string | null>(null)

  // 검사항목 대분류/중분류
  const { useCodeOptions } = useSystemCode(['TC'])
  const largeCateOptions = useCodeOptions('TC')
  const [selectedLargeCd, setSelectedLargeCd] = useState<string>('')
  const { mediumCateTstCdList } = useMediumCateTstCd(selectedLargeCd, true)
  const largeOptions = useMemo(
    () => [{ label: '전체', value: '' }, ...largeCateOptions],
    [largeCateOptions]
  )
  const mediumOptions = useMemo(
    () => [
      { label: '전체', value: '' },
      ...(mediumCateTstCdList ?? []).map(item => ({
        label: item.cateNm,
        value: item.tstMediumCateCd,
      })),
    ],
    [mediumCateTstCdList]
  )

  // 검사부서 옵션
  const [deptOptions, setDeptOptions] = useState([{ label: '전체', value: '' }])
  const { callApi: getSimpleDepartments } = useApi<
    DepartmentSimpleSearchParam,
    DepartmentListSimpleResponse[]
  >({
    api: departmentService.getSimpleDepartments,
    onError: error => {
      console.error('검사부서 조회 실패:', getMessages(error))
    },
  })

  const sortDeptTree = useCallback((items: DepartmentListSimpleResponse[]) => {
    const map = new Map<string, DepartmentListSimpleResponse>()
    items.forEach(item => map.set(item.deptCd, item))
    const childrenMap = new Map<string, DepartmentListSimpleResponse[]>()
    items.forEach(item => {
      const key = item.upDeptCd ?? 'root'
      if (!childrenMap.has(key)) childrenMap.set(key, [])
      childrenMap.get(key)!.push(item)
    })
    childrenMap.forEach(list => list.sort((a, b) => a.sortOrder - b.sortOrder))
    const result: DepartmentListSimpleResponse[] = []
    const rootNodes = items
      .filter(item => !item.upDeptCd || !map.has(item.upDeptCd))
      .sort((a, b) => a.sortOrder - b.sortOrder)
    const dfs = (parentCd: string) => {
      const children = childrenMap.get(parentCd)
      if (!children) return
      for (const child of children) {
        result.push(child)
        dfs(child.deptCd)
      }
    }
    rootNodes.forEach(root => {
      result.push(root)
      dfs(root.deptCd)
    })
    return result
  }, [])

  useEffect(() => {
    getSimpleDepartments({ deptTypeCd: 'DT_TS', deptLvls: [3, 4] }).then(
      (res: DepartmentListSimpleResponse[]) => {
        const sorted = sortDeptTree(res ?? [])
        setDeptOptions([
          { label: '전체', value: '' },
          ...sorted.map(item => ({
            label:
              item.deptLvl === 4
                ? `\u00A0\u00A0\u00A0${item.deptNm}`
                : item.deptNm,
            value: item.deptCd,
          })),
        ])
      }
    )
  }, [sortDeptTree])

  // 선택된 행 상태
  const [selectedRow, setSelectedRow] = useState<AmtChangeResponse | null>(null)
  const [selectedRowId, setSelectedRowId] = useState<string | undefined>(
    undefined
  )

  // 로딩 상태
  const [isApproving, setIsApproving] = useState(false)

  // 권한
  const { hasAnyRoles } = useAuthUserStore()
  const isSuperDeleteRole = hasAnyRoles(['RO_BMP', 'RO_DPP'])

  // 다이얼로그
  const testApproveDlg = useDialog(DialogType.TestApproveDlg)
  const chargeApproveHistoryDlg = useDialog(DialogType.ChargeApproveHistoryDlg)
  const { openAlert } = useDialog(DialogType.CustomDlg)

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
      setDirectCdNmDisplay(draft.directCdNmDisplay)
      setCustCdNmDisplay(draft.custCdNmDisplay)
      setTstCdNmDisplay(draft.tstCdNmDisplay)
      setCreatorIdNmDisplay(draft.creatorIdNmDisplay)
      setPatientNmDisplay(draft.patientNmDisplay)
      setIsAccrdToggle(draft.isAccrdToggle)
      setSelectedLargeCd(draft.selectedLargeCd)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values,
      searchParam,
      directCdNmDisplay,
      custCdNmDisplay,
      tstCdNmDisplay,
      creatorIdNmDisplay,
      patientNmDisplay,
      isAccrdToggle,
      selectedLargeCd,
    })
  }, [
    values,
    searchParam,
    directCdNmDisplay,
    custCdNmDisplay,
    tstCdNmDisplay,
    creatorIdNmDisplay,
    patientNmDisplay,
    isAccrdToggle,
    selectedLargeCd,
    saveDraft,
  ])

  // 목록 강제 갱신 (searchParam 참조 변경을 위해 _t 타임스탬프 사용)
  const refreshList = useCallback(async () => {
    await formik.setFieldValue('_t', Date.now())
    submitForm()
  }, [formik, submitForm])

  // 날짜 핸들러 (Date → 'YYYY-MM-DD' 변환)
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

  // 직접거래처 자동완성 핸들러
  const directCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setDirectCdNmDisplay(
          `${e.selectedItem.directAcctCd} - ${e.selectedItem.directAcctNm}`
        )
        formik.setFieldValue('directAcctCd', e.selectedItem.directAcctCd)
        formik.setFieldValue('directCdNm', null)
      } else {
        setDirectCdNmDisplay(e.value)
        formik.setFieldValue('directCdNm', e.value)
        formik.setFieldValue('directAcctCd', null)
      }
    },
    [formik]
  )

  // 재수탁거래처 자동완성 핸들러
  const custCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setCustCdNmDisplay(
          `${e.selectedItem.custCd} - ${e.selectedItem.custNm}`
        )
        formik.setFieldValue('custCd', e.selectedItem.custCd)
        formik.setFieldValue('custCdNm', null)
      } else {
        setCustCdNmDisplay(e.value)
        formik.setFieldValue('custCdNm', e.value)
        formik.setFieldValue('custCd', null)
      }
    },
    [formik]
  )

  // 검사코드 자동완성 핸들러
  const tstCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setTstCdNmDisplay(`${e.selectedItem.tstCd} - ${e.selectedItem.tstNm}`)
        formik.setFieldValue('tstCd', e.selectedItem.tstCd)
        formik.setFieldValue('tstCdNm', null)
      } else {
        setTstCdNmDisplay(e.value)
        formik.setFieldValue('tstCdNm', e.value)
        formik.setFieldValue('tstCd', null)
      }
    },
    [formik]
  )

  // 등록자 자동완성 핸들러
  const creatorIdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setCreatorIdNmDisplay(
          `${e.selectedItem.userId} - ${e.selectedItem.userNm}`
        )
        formik.setFieldValue('creator', e.selectedItem.userId)
        formik.setFieldValue('creatorNm', e.selectedItem.userNm)
        formik.setFieldValue('creatorIdNm', null)
      } else {
        setCreatorIdNmDisplay(e.value)
        formik.setFieldValue('creatorIdNm', e.value)
        formik.setFieldValue('creator', null)
        formik.setFieldValue('creatorNm', null)
      }
    },
    [formik]
  )

  // 수진자 자동완성 핸들러
  const patientNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setPatientNmDisplay(e.selectedItem.patNm)
        formik.setFieldValue('patientId', e.selectedItem.patientId)
        formik.setFieldValue('patientNm', null)
      } else {
        setPatientNmDisplay(e.value)
        formik.setFieldValue('patientNm', e.value)
        formik.setFieldValue('patientId', null)
      }
    },
    [formik]
  )

  // 대분류(사유코드) 변경 핸들러
  const handleReasonLevel1Change = useCallback(
    (e: { target: { name: string; value: any } }) => {
      setReasonLevel1Cd(e.target.value)
      // 대분류 변경 시 상세코드 초기화
      formik.setFieldValue('priceChangeCd', null)
    },
    [formik]
  )

  // 검사항목 대분류 변경 핸들러
  const handleTstLargeCateCdChange = useCallback(
    (e: { target: { name: string; value: any } }) => {
      const val = e.target.value || null
      setSelectedLargeCd(val ?? '')
      formik.setFieldValue('tstLargeCateCd', val)
      formik.setFieldValue('tstMediumCateCd', null)
    },
    [formik]
  )

  // 검사항목 중분류 변경 핸들러
  const handleTstMediumCateCdChange = useCallback(
    (e: { target: { name: string; value: any } }) => {
      formik.setFieldValue('tstMediumCateCd', e.target.value || null)
    },
    [formik]
  )

  // 검사부서 변경 핸들러
  const handleDeptCdChange = useCallback(
    (e: { target: { name: string; value: any } }) => {
      formik.setFieldValue('deptCd', e.target.value || null)
    },
    [formik]
  )

  // 초기화 핸들러
  const handleInitializeSearch = useCallback(() => {
    handleReset()
    setDirectCdNmDisplay('')
    setCustCdNmDisplay('')
    setTstCdNmDisplay('')
    setCreatorIdNmDisplay('')
    setPatientNmDisplay('')
    setReasonLevel1Cd(null)
    setSelectedLargeCd('')
  }, [handleReset])

  // Row 클릭 핸들러
  const handleRowClick = useCallback(
    (e: { data: any; originalEvent?: any }) => {
      const rowData = e.data as AmtChangeResponse
      setSelectedRow(rowData)
      setSelectedRowId(rowData.amtChgId)
    },
    []
  )

  // 승인 처리 (다이얼로그에서 호출)
  const handleApproveCharge = useCallback(
    async (apprMemo?: string) => {
      if (!selectedRow?.amtChgId) {
        openAlert('알림', '승인할 항목을 선택해주세요.')
        return
      }
      setIsApproving(true)
      try {
        await amtChangeService.approveAmtChange({
          amtChgId: selectedRow.amtChgId,
          apprMemo,
        })
        testApproveDlg.closeDialog()
        setSelectedRow(null)
        setSelectedRowId(undefined)
        openAlert('성공', '승인 처리되었습니다.')
        await formik.setFieldValue('_t', Date.now())
        submitForm() // 목록 새로고침
      } catch (error: any) {
        const errorMessage = error?.response?.data?.detail || getMessages(error)
        openAlert('오류', `승인 요청 실패: ${errorMessage}`)
      } finally {
        setIsApproving(false)
      }
    },
    [selectedRow, submitForm, openAlert, testApproveDlg, formik]
  )

  // 승인 다이얼로그 열기
  const handleOpenApproveDialog = useCallback(() => {
    if (!selectedRow?.amtChgId) {
      openAlert('알림', '승인할 항목을 선택해주세요.')
      return
    }
    if (selectedRow.lastApprStatCd !== 'LAST_I') {
      openAlert('알림', '결재중인 항목만 승인할 수 있습니다.')
      return
    }
    testApproveDlg.openDialog({
      data: { amtChgId: selectedRow.amtChgId },
      actions: {
        onApprove: handleApproveCharge,
      },
    })
  }, [selectedRow, openAlert, testApproveDlg, handleApproveCharge])

  // 수정 다이얼로그 열기
  const testDetailDlg = useDialog(DialogType.TestDetailDlg)
  const handleOpenEditDialog = useCallback(() => {
    if (!selectedRow?.amtChgId) {
      openAlert('알림', '수정할 항목을 선택해주세요.')
      return
    }
    if (selectedRow.lastApprStatCd !== 'LAST_T') {
      openAlert('알림', '임시저장 상태인 항목만 수정할 수 있습니다.')
      return
    }
    testDetailDlg.openDialog({
      data: { mode: 'edit', amtChgId: selectedRow.amtChgId },
      actions: { refresh: refreshList },
    })
  }, [selectedRow, openAlert, testDetailDlg, refreshList])

  // 승인이력 다이얼로그 열기
  const handleHistoryClick = useCallback(() => {
    if (!selectedRow?.amtChgId) {
      openAlert('알림', '승인이력을 조회할 항목을 선택해주세요.')
      return
    }
    if (!selectedRow?.apprInfoNo) {
      openAlert('알림', '결재정보가 없습니다.')
      return
    }
    chargeApproveHistoryDlg.openDialog({
      data: { apprInfoNo: selectedRow.apprInfoNo },
    })
  }, [selectedRow, chargeApproveHistoryDlg, openAlert])

  // 삭제 핸들러
  const [isDeleting, setIsDeleting] = useState(false)
  const handleDelete = useCallback(async () => {
    if (!selectedRow?.amtChgId) {
      openAlert('알림', '삭제할 항목을 선택해주세요.')
      return
    }

    const status = selectedRow.lastApprStatCd
    if (status === 'LAST_C' && !isSuperDeleteRole) {
      openAlert('알림', '결재완료된 항목은 삭제할 수 없습니다.')
      return
    }

    let confirmMsg = '선택한 항목을 삭제하시겠습니까?'
    if (status === 'LAST_I') {
      confirmMsg =
        '결재 중인 항목을 삭제하면 결재 정보도 함께 삭제됩니다. 계속하시겠습니까?'
    } else if (status === 'LAST_C') {
      confirmMsg = '결재완료된 항목입니다. 정말 삭제하시겠습니까?'
    }

    if (!window.confirm(confirmMsg)) {
      return
    }

    setIsDeleting(true)
    try {
      await amtChangeService.deleteAmtChange(selectedRow.amtChgId)
      setSelectedRow(null)
      setSelectedRowId(undefined)
      openAlert('성공', '삭제되었습니다.')
      refreshList()
    } catch (error: any) {
      const errorMessage = error?.response?.data?.detail || getMessages(error)
      openAlert('오류', `삭제 실패: ${errorMessage}`)
    } finally {
      setIsDeleting(false)
    }
  }, [selectedRow, openAlert, isSuperDeleteRole, refreshList])

  return {
    pageTitle,
    // 검색 관련
    searchParam,
    values,
    handleChange,
    submitForm,
    refreshList,
    handleInitializeSearch,

    // 검색조건 펼치기/접기
    isAccrdToggle,
    setIsAccrdToggle,

    // 직접거래처 자동완성
    directCdNmDisplay,
    directCdNmAutoCompleteHandleChange,

    // 재수탁거래처 자동완성
    custCdNmDisplay,
    custCdNmAutoCompleteHandleChange,

    // 검사코드 자동완성
    tstCdNmDisplay,
    tstCdNmAutoCompleteHandleChange,

    // 등록자 자동완성
    creatorIdNmDisplay,
    creatorIdNmAutoCompleteHandleChange,

    // 수진자 자동완성
    patientNmDisplay,
    patientNmAutoCompleteHandleChange,

    // 사유코드 대분류
    reasonLevel1Cd,
    handleReasonLevel1Change,

    // 검사항목 대분류/중분류
    largeOptions,
    mediumOptions,
    handleTstLargeCateCdChange,
    handleTstMediumCateCdChange,

    // 검사부서
    deptOptions,
    handleDeptCdChange,

    // API 서비스
    amtChangeService,

    // 선택된 행 상태
    selectedRow,
    setSelectedRow,
    selectedRowId,
    handleRowClick,

    // 승인 관련
    handleOpenApproveDialog,
    handleApproveCharge,
    isApproving,

    // 수정/삭제 관련
    isSuperDeleteRole,
    handleOpenEditDialog,
    handleDelete,
    isDeleting,

    // 승인이력 관련
    handleHistoryClick,
  }
}
