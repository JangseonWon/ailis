import { FormBtn } from '@/components'
import {
  monthlyTargetItem,
  salesTargetResponse,
  salesTargetSaveRequest,
} from '@/core/dto/api/salesTarget.dto'
import { salesTargetService } from '@/core/services/api/salesTarget.service'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { getMessages } from '@utils/shared/common.utils'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import * as Yup from 'yup'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { usePageDraft } from '@hooks/shared/usePageDraft'

// Validation Schema
const validationSchema = Yup.array().of(
  Yup.object({
    monthlyTarget: Yup.string()
      .required('월매출목표는 필수입니다')
      .matches(/^[0-9]*$/, '숫자만 입력 가능합니다'),
    month: Yup.number().required(),
    salesTeamCd: Yup.string().required(),
    prevYearSales: Yup.number().required(),
  })
)
export const useSalesTarget = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: {
      year: string
      directAcctCd: string
      salsTeamCd: string
      empUserId: string
    }
    searchParam: {
      year: string
      directAcctCd: string
      salsTeamCd: string
      empUserId: string
    }
    directAcctDisplay: string
    empUserDisplay: string
  }>({ version: 1 })

  // ===== 변수 선언 =====
  const [selectedTarget, setSelectedTarget] =
    useState<salesTargetResponse | null>() // 현재 선택된 매출 목표 관리
  const [directAcctDisplay, setDirectAcctDisplay] = useState('') // 직접거래처 자동완성 display 상태 관리
  const [empUserDisplay, setEmpUserDisplay] = useState('') // 담당영업 자동완성 display 상태 관리
  const [targetItems, setTargetItems] = useState<monthlyTargetItem[]>([]) // 월매출목표 관리
  const [refreshKey, setRefreshKey] = useState(0) // apiDataTable 재조회 트리거
  const [monthRefreshKey, setMonthRefreshKey] = useState(0) // 월매출 apiDataTable 재조회 트리거
  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { getSystemCodeName, useCodeOptions } = useSystemCode(['SLTM'])
  const salsTeamCdOptions = useMemo(
    () => [{ label: '전체', value: '' }, ...useCodeOptions('SLTM')],
    [useCodeOptions]
  )

  // ===== 검색 폼 관리 (useSearchForm 사용) =====
  const yearSearchForm = useSearchForm(
    {
      year: dayjs().format('YYYY-MM-DD'),
      directAcctCd: '',
      salsTeamCd: '',
      empUserId: '',
    },
    () => {
      setRefreshKey(prev => prev + 1)
    }
  )

  const monthSearchForm = useSearchForm(
    {
      year: dayjs().format('YYYY'),
      custCd: '',
    },
    () => {}
  )

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      yearSearchForm.setValues(draft.values)
      yearSearchForm.setSearchParams(draft.searchParam)
      setDirectAcctDisplay(draft.directAcctDisplay)
      setEmpUserDisplay(draft.empUserDisplay)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values: yearSearchForm.values,
      searchParam: yearSearchForm.searchParam,
      directAcctDisplay,
      empUserDisplay,
    })
  }, [yearSearchForm.values, yearSearchForm.searchParam, directAcctDisplay, empUserDisplay, saveDraft])

  const mergedSearchParam = useMemo(() => {
    return {
      ...yearSearchForm.searchParam,
      year: dayjs(yearSearchForm.searchParam.year).format('YYYY'),
      _refreshKey: refreshKey,
    }
  }, [yearSearchForm.searchParam, refreshKey])

  const mergedMonthSearchParam = useMemo(() => {
    return {
      ...monthSearchForm.searchParam,
      _refreshKey: monthRefreshKey,
    }
  }, [monthSearchForm.searchParam, monthRefreshKey])

  // ===== API 호출 =====
  // 월매출목표 저장 api
  const { callApi: saveSalesTargets } = useApi({
    api: salesTargetService.saveSalesTargets,
    onSuccess: () => {
      openAlert('수정 완료', '월매출목표를 수정했습니다.')
      setRefreshKey(prevState => prevState + 1)
    },
    onError: err => {
      console.error(err)
      openAlert(
        '오류',
        `월매출목표 수정을 실패했습니다.\n${getMessages(err) || '알 수 없는 오류'}`
      )
    },
  })

  // ===== Formik 필드 onChange 핸들러 =====
  // 검색 버튼 핸들러
  const handleSearch = async () => {
    setSelectedTarget(null)

    // month 검색 폼 초기화
    monthSearchForm.setSearchParams({
      year: dayjs().format('YYYY'),
      custCd: '',
    })

    return yearSearchForm.submitForm()
  }

  // 검색 초기화 핸들러
  const handleReset = useCallback(() => {
    setDirectAcctDisplay('')
    setEmpUserDisplay('')
    yearSearchForm.handleReset()
  }, [yearSearchForm])

  // 매출 목표 클릭 핸들러
  const handleSelectionChange = useCallback((e: any) => {
    if (!e?.value) {
      return
    }

    setSelectedTarget(e.value)

    // 상세 조회 params 수정
    monthSearchForm.setSearchParams({
      ...monthSearchForm.searchParam,
      year: e.value.year,
      custCd: e.value.custCd,
    })
  }, [])

  // 직접거래처 자동 완성 핸들러
  const handleAcctAutoComp = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setDirectAcctDisplay(
          `${e.selectedItem.directAcctCd} - ${e.selectedItem.directAcctNm}`
        )
        yearSearchForm.setFieldValue(
          'directAcctCd',
          e.selectedItem.directAcctCd
        )
      } else {
        setDirectAcctDisplay(e.value)
        yearSearchForm.setFieldValue('directAcctCd', e.value)
      }
    },
    [yearSearchForm]
  )

  // 담당영업 자동완성 핸들러
  const handleEmpUserAutoComp = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setEmpUserDisplay(
          `${e.selectedItem.empUserId} - ${e.selectedItem.empUserNm}`
        )
        yearSearchForm.setFieldValue(
          'empUserId',
          String(e.selectedItem.empUserId)
        )
      } else {
        setEmpUserDisplay(e.value)
        yearSearchForm.setFieldValue('empUserId', String(e.value))
      }
    },
    [yearSearchForm]
  )

  // 연매출 변경 시 상세(월매출) state 저장
  const handleTableValueChange = (rows: any[]) => {
    setTargetItems(rows as monthlyTargetItem[])
  }

  // 월매출목표 항목 수정 핸들러
  const handleModifiedRows = (modifiedRows: any) => {
    if (modifiedRows.updatedRows.length === 0) {
      openAlert('오류', '월매출목표를 수정해주세요.')
      return
    }

    const updated: any[] = modifiedRows.updatedRows

    // targetItems 업데이트
    const newItems: monthlyTargetItem[] = targetItems.map(item => {
      const updatedItem = updated.find(
        u => u.month === item.month && u.salesTeamCd === item.salesTeamCd
      )

      if (updatedItem) {
        return {
          ...item,
          monthlyTarget: updatedItem.monthlyTarget, // 월매출 목표만 교체
        }
      }
      return item
    })

    setTargetItems(newItems)
    handleUpdate(newItems)
  }

  // 월매출목표 수정 핸들러
  const handleUpdate = useCallback(
    async (updateItems: monthlyTargetItem[]) => {
      try {
        await validationSchema.validate(updateItems, {
          abortEarly: false,
        })
      } catch (error) {
        if (error instanceof Yup.ValidationError) {
          const errorMessages = error.errors.map(msg => `• ${msg}`).join('\n')
          openAlert('입력값 검증 오류', errorMessages)
          return
        }
      }

      const data: salesTargetSaveRequest = {
        year: selectedTarget?.year ?? '',
        custCd: selectedTarget?.custCd ?? '',
        monthlyTargets: updateItems.map(item => ({
          month: item.month,
          salsTeamCd: item.salesTeamCd,
          monthlyTarget: item.monthlyTarget,
          prevYearSales: item.prevYearSales,
        })),
      }

      await saveSalesTargets(data)
    },
    [selectedTarget, targetItems, saveSalesTargets]
  )

  // 엑셀 다운로드 핸들러
  const handleExcelDownload = useCallback(async () => {
    const response = await salesTargetService.getSalesTargetExcel({
      ...mergedSearchParam,
      year: mergedSearchParam.year,
    })
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `매출목표_${yearSearchForm.searchParam.year}_${dayjs().format('YYYYMMDDHHmm')}.xlsx` // 파일 이름 설정(매출목표_YYYY_YYYYMMDDHHmm.xlsx)
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [yearSearchForm.searchParam])

  // ===== Formik 설정 =====
  // topBtns 설정
  const yearBtns: FormBtn[] = useMemo(
    () => [
      {
        key: 'excel',
        action: handleExcelDownload,
        txt: '엑셀 다운로드',
        authorities: ['AU_SLM'],
      },
    ],
    [handleExcelDownload]
  )

  const monthBtns: DataTableTopBtn[] = useMemo(
    () => [
      {
        key: 'add',
        txt: '전년도매출가져오기',
        action: () => setMonthRefreshKey(prev => prev + 1),
        authorities: ['AU_SLM'],
      },
      {
        key: 'save',
        action: modifiedRows => {
          handleModifiedRows(modifiedRows)
        },
        authorities: ['AU_SLM'],
      },
    ],
    [handleModifiedRows]
  )

  const yearColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '년도',
        field: 'year',
        sortable: true,
      },
      {
        header: '고객코드',
        field: 'custCd',
        sortable: true,
      },
      {
        header: '고객명',
        field: 'custNm',
        style: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '영업팀',
        field: 'salesTeamCd',
        body: rowData =>
          rowData.salesTeamCd
            ? getSystemCodeName('SLTM', rowData.salesTeamCd)
            : '',
        sortable: true,
      },
      {
        header: '담당영업',
        field: 'empUserNm',
        sortable: true,
      },
      {
        header: '매출목표',
        field: 'totalTarget',
        bodyStyle: { textAlign: 'right' },
        body: rowData => rowData.totalTarget.toLocaleString(),
        sortable: true,
      },
      {
        header: '전년도매출',
        field: 'prevYearSales',
        bodyStyle: { textAlign: 'right' },
        body: rowData => rowData.prevYearSales.toLocaleString(),
        sortable: true,
      },
      {
        header: '목표성장률',
        field: 'targetGrowthRate',
        style: { textAlign: 'right' },
        body: rowData =>
          rowData.targetGrowthRate
            ? rowData.targetGrowthRate.toString() + '%'
            : '0%',
        sortable: true,
      },
    ],
    []
  )

  const monthColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '월',
        field: 'month',
        bodyStyle: { width: '50px' },
      },
      {
        header: '영업팀',
        field: 'salesTeamCd',
        bodyStyle: { width: '80px' },
        body: rowData =>
          rowData.salesTeamCd
            ? getSystemCodeName('SLTM', rowData.salesTeamCd)
            : '',
      },
      {
        header: '전년도 월매출',
        field: 'prevYearSales',
        bodyStyle: { width: '100px', textAlign: 'right' },
        body: rowData => rowData.prevYearSales.toLocaleString(),
      },
      {
        header: '월매출목표',
        field: 'monthlyTarget',
        bodyStyle: { width: '100px', textAlign: 'right' },
        body: rowData => rowData.monthlyTarget.toLocaleString(),
        editorType: 'input',
      },
    ],
    []
  )

  return {
    yearColumns,
    monthColumns,
    yearSearchForm,
    directAcctDisplay,
    empUserDisplay,
    handleAcctAutoComp,
    handleEmpUserAutoComp,
    handleSearch,
    handleReset,
    emptyMessage,
    mergedSearchParam,
    mergedMonthSearchParam,
    selectedTarget,
    handleSelectionChange,
    handleTableValueChange,
    yearBtns,
    monthBtns,
    salsTeamCdOptions,
  }
}
