import {
  ChargeResponse,
  ChargeSearchParam,
} from '@/core/dto/customer/charge.dto'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import chargeService from '@/core/services/customer/charge.service'
import { usePageDraft } from '@/hooks/shared/usePageDraft'
import { usePageManagement } from '@/hooks/shared/usePageManagement'
import { useSearchForm } from '@/hooks/shared/useSearchForm'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import { handleIdNmAutoCompleteChange } from '@/hooks/shared/autoCompleteFieldHandlers'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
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
}

const allOption = { label: '전체', value: '' }

// 공통 코드 상수
const APPROVAL_STATUS_CODE = 'LAST'
const CURRENCY_CODE = 'CRCY'

export const useChargeManagement = () => {
  const { pageTitle } = usePageManagement('고객 수가 관리')
  const [selectedCharge, setSelectedCharge] = useState<ChargeResponse | null>(
    null
  )
  const [selectedRowId, setSelectedRowId] = useState<string | undefined>(
    undefined
  )
  const [salesOfficeOptions, setSalesOfficeOptions] = useState<any[]>([])
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [empUserIdNmDisplay, setEmpUserIdNmDisplay] = useState('')
  const [tstCdNmDisplay, setTstCdNmDisplay] = useState('')
  const chargeDetailDlg = useDialog(DialogType.ChargeDetailDlg)
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const refreshTableRef = useRef<(() => void) | null>(null)
  const isDraftReadyRef = useRef(false)

  const { getSystemCodeName, useCodeOptions } = useSystemCode([
    APPROVAL_STATUS_CODE,
    CURRENCY_CODE,
  ])
  const approvalStatusOptions = [
    allOption,
    ...useCodeOptions(APPROVAL_STATUS_CODE),
  ]
  const currencyOptions = useCodeOptions(CURRENCY_CODE)

  const {
    searchParam,
    values,
    handleChange: formikHandleChange,
    handleReset,
    submitForm,
    formik,
    setSearchParams,
    setValues,
  } = useSearchForm(initialSearchValues, () => {})
  const { getDraft, saveDraft } = usePageDraft<{
    values: ChargeSearchParam
    searchParam: ChargeSearchParam
    selectedCharge: ChargeResponse | null
    selectedRowId?: string
    custCdNmDisplay: string
    empUserIdNmDisplay: string
    tstCdNmDisplay: string
  }>({
    version: 1,
  })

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
      setSelectedRowId(chargeData.custChargeId?.toString())
    },
    []
  )

  const setRefreshTable = useCallback((refresh: () => void) => {
    refreshTableRef.current = refresh
  }, [])

  const handleAddClick = useCallback(() => {
    chargeDetailDlg.openDialog({
      actions: { onSuccess: refreshTableRef.current || (() => {}) },
    })
  }, [chargeDetailDlg])

  const handleEditClick = useCallback(() => {
    if (!selectedCharge) {
      openAlert('알림', '수정할 항목을 선택해주세요.')
      return
    }
    chargeDetailDlg.openDialog({
      dialogKind: 'modify',
      data: { custChargeId: selectedCharge.custChargeId },
      actions: { onSuccess: refreshTableRef.current || (() => {}) },
    })
  }, [selectedCharge, chargeDetailDlg, openAlert])

  const handleExcelDownload = useCallback(async () => {
    try {
      const response = await chargeService.getChargeExcel({ ...searchParam, isExcel: true })
      const url = window.URL.createObjectURL(new Blob([response.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute(
        'download',
        `고객수가목록_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
      )
      document.body.appendChild(link)
      link.click()
      link.remove()
    } catch (error) {
      console.error('Excel download failed:', error)
      openAlert('오류', '엑셀 다운로드에 실패했습니다.')
    }
  }, [searchParam, openAlert])

  useEffect(() => {
    const fetchSalesOffices = async () => {
      try {
        const response = await chargeService.getSalesOffices()
        const options = response.data
          .map(office => ({
            label: office.deptNm,
            value: office.deptCd,
          }))
          .sort((a, b) => a.label.localeCompare(b.label))
        setSalesOfficeOptions([allOption, ...options])
      } catch (error) {
        console.error('Failed to fetch sales offices:', error)
      }
    }
    fetchSalesOffices()
  }, [])

  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchParams(draft.searchParam)
      setValues(draft.values)
      setSelectedCharge(draft.selectedCharge)
      setSelectedRowId(draft.selectedRowId)
      setCustCdNmDisplay(draft.custCdNmDisplay)
      setEmpUserIdNmDisplay(draft.empUserIdNmDisplay)
      setTstCdNmDisplay(draft.tstCdNmDisplay)
    }
    isDraftReadyRef.current = true
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return

    saveDraft({
      values,
      searchParam,
      selectedCharge,
      selectedRowId,
      custCdNmDisplay,
      empUserIdNmDisplay,
      tstCdNmDisplay,
    })
  }, [
    custCdNmDisplay,
    empUserIdNmDisplay,
    saveDraft,
    searchParam,
    selectedCharge,
    selectedRowId,
    tstCdNmDisplay,
    values,
  ])

  const dtColumns: EditorColumnProps[] = useMemo(
    () => [
      { header: '고객코드', field: 'custCd' },
      { header: '고객명', field: 'custNm' },
      { header: '영업소', field: 'bzoffiNm' },
      { header: '검사코드', field: 'tstCd' },
      { header: '검사명', field: 'tstNm' },
      { header: '시작일자', field: 'applyStartDt' },
      { header: '종료일자', field: 'applyEndDt' },
      {
        header: '통화',
        field: 'crcyCd',
        body: (rowData: ChargeResponse) =>
          getSystemCodeName(CURRENCY_CODE, rowData.crcyCd),
      },
      {
        header: '공급가액',
        field: 'supval',
        body: (rowData: ChargeResponse) => rowData.supval?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '부가세',
        field: 'addtax',
        body: (rowData: ChargeResponse) => rowData.addtax?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '특별수가',
        field: 'specialCharge',
        body: (rowData: ChargeResponse) =>
          rowData.specialCharge?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '등록일자',
        field: 'createDtime',
        body: (rowData: ChargeResponse) => {
          return rowData.createDtime ? rowData.createDtime.split('T')[0] : ''
        },
      },
      { header: '등록자', field: 'creator' },
      {
        header: '승인상태',
        field: 'lastApprStatCd',
        body: (rowData: ChargeResponse) =>
          getSystemCodeName(APPROVAL_STATUS_CODE, rowData.lastApprStatCd),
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
    handleExcelDownload,
    handleAddClick,
    handleEditClick,
    submitForm,
    setSelectedCharge,
    setRefreshTable,
    selectedRowId,
    handleRowClick,
  }
}
