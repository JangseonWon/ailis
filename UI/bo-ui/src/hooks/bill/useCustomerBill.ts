import {
  DemandRegisterResponse,
  DemandRequest,
  DemandResponse,
  DemandSearchDto,
  DemandSearchFormDto,
  RequestResponse,
  RequestSearchDto,
  SalesSlipProgress,
} from '@/core/dto/bill/customerBill.dto'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import { MediumCateCdResDto } from '@/core/dto/tst/tstCate.dto'
import { TestItemResponse } from '@/core/dto/tst/tstItem.dto'
import { customerBillService } from '@/core/services/bill/customerBill.service'
import customerService from '@/core/services/customer/customer.service'
import tstCateService from '@/core/services/tst/tstCate.service'
import {
  DataTableTopBtn,
  ModifiedRows,
} from '@components/shared/datatable/DataTableTopBtns'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { ColumnEvent, ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

const lastMonth = dayjs().subtract(1, 'month')
const initialSearchValues: DemandSearchFormDto = {
  clcdYn: 'CLCD_N',
  startDt: lastMonth.startOf('month').format('YYYY-MM-DD'),
  endDt: lastMonth.endOf('month').format('YYYY-MM-DD'),
  custCd: '',
  branchCd: '',
}
const initialApiValues: DemandSearchDto = {
  clcdYn: 'CLCD_N',
  startDt: lastMonth.startOf('month').format('YYYY-MM-DD'),
  endDt: lastMonth.endOf('month').format('YYYY-MM-DD'),
  custCd: '',
  branchCd: '',
}

export const useCustomerBill = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: DemandSearchFormDto
    searchParam: DemandSearchDto
    custCdNmDisplay: string
  }>({ version: 3 })

  const [selectedRow, setSelectedRow] = useState<DemandResponse | any>(null)
  const [checkboxSelection, setCheckboxSelection] = useState<
    DemandResponse[] | any[]
  >([])

  const [demandData, setDemandData] = useState<DemandResponse[]>([])
  const [requestData, setRequestData] = useState<RequestResponse[] | []>([])
  const [requestSearchParam, setRequestSearchParam] =
    useState<RequestSearchDto | null>(null)
  const [salesOfficeOptions, setSalesOfficeOptions] = useState<
    { label: string; value: string }[]
  >([])
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [apiSearchParam, setApiSearchParam] =
    useState<DemandSearchDto>(initialApiValues)

  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { openDialog: openChargeRecalcDlg } = useDialog(
    DialogType.ChargeRecalcDlg
  )
  const { getSystemCodeName, useCodeOptions } = useSystemCode(['CLCD', 'RQDV'])

  const demandTypeOptions = useCodeOptions('CLCD')

  const [categoryData, setCategoryData] = useState<MediumCateCdResDto[]>([])

  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])

  const { callApi: recalculateBillingDemands } = useApi({
    api: customerBillService.recalculateBillingDemands,
    onError: () => {
      openAlert('오류', '청구 수가 재계산중 오류가 발생했습니다.')
    },
  })

  const { callApi: deleteDemand } = useApi({
    api: customerBillService.deleteDemand,
    onError: () => {
      openAlert('오류', '청구서 취소중 오류가 발생했습니다.')
    },
  })

  const [isSalesSlipSyncing, setIsSalesSlipSyncing] = useState(false)
  const [salesSlipProgress, setSalesSlipProgress] = useState({
    current: 0,
    total: 0,
  })

  const { callApi: getDemandListDomestic } = useApi({
    api: customerBillService.getDemandListDomestic,
    onSuccess: data => {
      setDemandData(data)
    },
  })

  const refreshDemandList = useCallback(async () => {
    await getDemandListDomestic(apiSearchParam)
    setRequestData([])
    setRequestSearchParam(null)
    setSelectedRow(null)
    setCheckboxSelection([])
  }, [apiSearchParam, getDemandListDomestic])

  const { callApi: getTstMediumCateCdApi } = useApi({
    api: (params: { largeCd?: string; useYn?: boolean }) =>
      tstCateService.getCategoriesByLargeCategory({
        largeCateCd: params.largeCd,
        useYn: params.useYn,
      }),
    onSuccess: data => {
      setCategoryData(data)
    },
  })

  useEffect(() => {
    getTstMediumCateCdApi({})
  }, [])

  const {
    values: searchValues,
    setFieldValue: setSearchFieldValue,
    handleChange: handleSearchChange,
    handleReset: handleSearchReset,
    setValues: setSearchValues,
    submitForm: submitSearchForm,
  } = useSearchForm<DemandSearchFormDto>(initialSearchValues, submitValues => {
    const params: DemandSearchDto = { ...submitValues }
    setApiSearchParam(params)
    getDemandListDomestic(params)
    setRequestData([])
    setRequestSearchParam(null)
    setCheckboxSelection([])
    setSelectedRow(null)
  })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchValues(draft.values)
      setApiSearchParam(draft.searchParam)
      setCustCdNmDisplay(draft.custCdNmDisplay)
      getDemandListDomestic(draft.searchParam)
    } else {
      getDemandListDomestic(initialApiValues)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values: searchValues,
      searchParam: apiSearchParam,
      custCdNmDisplay,
    })
  }, [searchValues, apiSearchParam, custCdNmDisplay, saveDraft])

  const left = window.screen.width / 2 - 800 / 2
  const top = window.screen.height / 2 - 600 / 2
  const handleReset = useCallback(() => {
    handleSearchReset()
    setCustCdNmDisplay('')
  }, [handleSearchReset, custCdNmDisplay])

  // 청구서 미리보기, 출력용 formik
  const formik = useFormik({
    initialValues: {
      coverPrintYn: 'n',
      itemPrintYn: 'n',
      patientPrintYn: 'n',
      periodType: '',
      displyCode: '',
      zeroPriceDisplyYn: 'n',
      displyCharge: 'n',
      subTotalType: '',
      information: '',
      demandStartDt: apiSearchParam.startDt,
      demandEndDt: apiSearchParam.endDt,
      directAcctCd: apiSearchParam.custCd,
      bzOfficeCd: apiSearchParam.branchCd,
      custCd: checkboxSelection.map(item => item.custCd),
      tstReqDivCd: '',
      closingCd: '',
      crcyCd: 'CRCY_KRW',
      popupType: 'PRINT',
    },
    onSubmit: async values => {
      openBillWindow(values.popupType as 'PRINT' | 'PREVIEW')
    },
  })

  const openBillWindow = useCallback(
    (popupType: 'PRINT' | 'PREVIEW') => {
      if (!checkboxSelection || checkboxSelection.length === 0) {
        openAlert('오류', '청구 내역을 선택해주세요.')
        return
      }
      if (
        formik.values.itemPrintYn === 'n' &&
        formik.values.patientPrintYn === 'n'
      ) {
        openAlert('오류', '항목 출력 또는 환자 출력 중 하나를 선택해주세요.')
        return
      }
      const values = { ...formik.values, popupType }
      const params = new URLSearchParams()
      Object.entries(values).forEach(([key, value]) => {
        if (Array.isArray(value)) {
          params.set(key, value.join('_'))
        } else {
          params.set(key, value as string)
        }
      })
      window.open(
        `/bill/Print?${params.toString()}&reportType=IS`,
        '_blank',
        `width=1200,height=900,left=${left},top=${top}`
      )
    },
    [checkboxSelection, formik.values, openAlert, left, top]
  )

  const handlePrint = useCallback(
    () => openBillWindow('PRINT'),
    [openBillWindow]
  )

  const handlePreview = useCallback(
    () => openBillWindow('PREVIEW'),
    [openBillWindow]
  )

  useEffect(() => {
    formik.setFieldValue(
      'custCd',
      checkboxSelection.map(item => item.custCd)
    )
    formik.setFieldValue('demandStartDt', apiSearchParam.startDt)
    formik.setFieldValue('demandEndDt', apiSearchParam.endDt)
    formik.setFieldValue('directAcctCd', apiSearchParam.custCd)
    formik.setFieldValue('bzOfficeCd', apiSearchParam.branchCd)
    formik.setFieldValue('tstReqDivCd', checkboxSelection[0]?.tstReqDivCd ?? '')
    formik.setFieldValue(
      'closingCd',
      checkboxSelection[0]?.demandId ? 'CLCD_Y' : 'CLCD_N'
    )
    formik.setFieldValue('crcyCd', 'CRCY_KRW')
  }, [checkboxSelection, apiSearchParam])

  const printPageInputData = [
    { val: '1', txt: '표지출력' },
    { val: '2', txt: '항목별' },
    { val: '3', txt: '수진자별' },
  ]

  const printPageValue = [
    formik.values.coverPrintYn === 'y' ? '1' : null,
    formik.values.itemPrintYn === 'y' ? '2' : null,
    formik.values.patientPrintYn === 'y' ? '3' : null,
  ].filter(Boolean) as string[]

  const handlePrintPageChange = ({ value }: { value: string[] }) => {
    formik.setFieldValue('coverPrintYn', value.includes('1') ? 'y' : 'n')
    formik.setFieldValue('itemPrintYn', value.includes('2') ? 'y' : 'n')
    formik.setFieldValue('patientPrintYn', value.includes('3') ? 'y' : 'n')
  }

  const custCdNmAutoCompleteHandleChange = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setCustCdNmDisplay(
          `${e.selectedItem.custCd} - ${e.selectedItem.custNm}`
        )
        handleSearchChange({
          target: { name: 'custCd', value: e.selectedItem.custCd },
        })
      } else {
        setCustCdNmDisplay(e.value)
        handleSearchChange({
          target: { name: 'custCd', value: '' },
        })
      }
    },
    [handleSearchChange, setCustCdNmDisplay]
  )

  const handleRowSelected = useCallback(
    (e: DemandResponse) => {
      setSelectedRow(e)
      // CLCD_Y(마감완료): 검색 범위가 청구일자 기준이므로 의뢰 날짜(demandStartDt/demandEndDt) 사용
      // CLCD_N(미청구): 검색 범위가 의뢰일자 기준이므로 searchParam 그대로 사용
      const startDt = e.demandId ? e.demandStartDt : apiSearchParam.startDt
      const endDt = e.demandId ? e.demandEndDt : apiSearchParam.endDt
      setRequestSearchParam({
        custCd: e.custCd ?? '',
        startDt,
        endDt,
        closingCd: e?.demandId ? 'CLCD_Y' : 'CLCD_N',
        tstReqDivCd: e.tstReqDivCd ?? undefined,
        crcyCd: e.crcyCd ?? undefined,
      })
    },
    [apiSearchParam]
  )

  // 청구서취소
  const handleCancelDemand = useCallback(() => {
    if (checkboxSelection.length === 0) {
      openAlert('오류', '먼저 청구내역을 선택해주세요.')
      return
    }

    const hasInvalidData = checkboxSelection.some(row => !row.demandId)
    if (hasInvalidData) {
      openAlert('오류', '선택한 항목 중 미청구건이 포함되어 있습니다.')
      return
    }

    const hasSalesSlip = checkboxSelection.some(row => row.slstmtNo)
    const message = hasSalesSlip
      ? '선택한 항목 중 매출전표(전표번호)가 생성된 건이 \n포함되어 있습니다.\n전표번호가 있어도 청구서를 완전히 삭제하시겠습니까?'
      : '청구서를 취소 하시겠습니까?'

    openConfirm('취소확인', message, async () => {
      try {
        for (const row of checkboxSelection) {
          await deleteDemand(row.demandId!)
        }
        await refreshDemandList()

        openAlert('취소완료', '청구서 취소가 완료되었습니다.')
      } catch (error: any) {
        console.error(error)
        const msg =
          error.response?.data?.detail || '취소 중 오류가 발생했습니다.'
        openAlert('오류', msg)
      }
    })
  }, [
    checkboxSelection,
    deleteDemand,
    refreshDemandList,
    openAlert,
    openConfirm,
  ])

  // 청구서생성
  const handleRegisterDemand = useCallback(
    (modifiedRows?: ModifiedRows) => {
      if (checkboxSelection.length === 0) {
        openAlert('오류', '먼저 청구내역을 선택해주세요.')
        return
      }

      const hasInvalidData = checkboxSelection.some(row => row.demandId)
      if (hasInvalidData) {
        openAlert('오류', '선택한 항목 중 청구완료건이 포함되어 있습니다.')
        return
      }

      openConfirm('생성확인', '청구서를 생성 하시겠습니까?', async () => {
        const settled = await Promise.allSettled(
          checkboxSelection.map(async row => {
            const modifiedRow = modifiedRows?.updatedRows.find(
              (u: any) =>
                u.custCd === row.custCd &&
                u.demandDt === row.demandDt &&
                u.demandStartDt === row.demandStartDt &&
                u.tstReqDivCd === row.tstReqDivCd &&
                u.crcyCd === row.crcyCd
            )

            const finalMemo = modifiedRow
              ? modifiedRow.demandMemo
              : row.demandMemo

            const demand: DemandRequest = {
              custCd: row.custCd,
              demandDt: row.demandDt,
              demandStartDt: row.demandStartDt,
              demandEndDt: row.demandEndDt,
              stndPrice: row.stndPrice.toString(),
              supval: row.supval.toString(),
              addtax: row.addtax.toString(),
              dscntRate: row?.dscntRate?.toString(),
              exrtId: row.exrtId,
              demandCharge: row.demandCharge.toString(),
              invcRecpEmailAddr: row.invcRecpEmailAddr,
              demandMemo: finalMemo,
              demandType: row.tstReqDivCd === 'RQDV_PR' ? '30' : '10',
              crcyCd: row.crcyCd ?? undefined,
            } as DemandRequest

            const res = await customerBillService.registerDemand(demand)
            return { row, response: res.data, finalMemo }
          })
        )

        const successItems = settled
          .filter(r => r.status === 'fulfilled')
          .map(
            r =>
              (
                r as PromiseFulfilledResult<{
                  row: DemandResponse
                  response: DemandRegisterResponse
                  finalMemo: string | undefined
                }>
              ).value
          )

        const failedPairs = settled
          .map((r, idx) => ({ result: r, row: checkboxSelection[idx] }))
          .filter(({ result }) => result.status === 'rejected')

        if (successItems.length > 0) await refreshDemandList()

        if (failedPairs.length > 0) {
          const failDetail = failedPairs
            .map(({ result, row }) => {
              const rawData = (result as PromiseRejectedResult).reason?.response
                ?.data
              let detail = '오류가 발생했습니다.'
              if (typeof rawData === 'string') {
                try {
                  const parsed = JSON.parse(rawData)
                  detail = parsed?.detail || parsed?.message || detail
                } catch {}
              } else if (rawData) {
                detail = rawData?.detail || rawData?.message || detail
              }
              return `• ${row.custNm ?? row.custCd}: ${detail}`
            })
            .join('\n')

          openAlert(
            '생성 결과',
            successItems.length > 0
              ? `성공: ${successItems.length}건 / 실패: ${failedPairs.length}건\n\n${failDetail}`
              : failedPairs.length === 1
                ? failDetail.replace(/^• .*?: /, '')
                : `실패: ${failedPairs.length}건\n\n${failDetail}`
          )
        } else {
          openAlert(
            '생성완료',
            `${successItems.length}건 청구서 생성이 완료되었습니다.`
          )
        }

        if (successItems.length === 0) setCheckboxSelection([])
      })
    },
    [checkboxSelection, refreshDemandList, openAlert, openConfirm]
  )

  // 청구수가재계산
  const handleSpecialChargeReCalc = useCallback(() => {
    if (checkboxSelection.length === 0) {
      openAlert('오류', '먼저 청구내역을 선택해주세요.')
      return
    }

    const bzoffiCds = [
      ...new Set(checkboxSelection.map((row: DemandResponse) => row.bzoffiCd)),
    ]
    if (bzoffiCds.length > 1) {
      openAlert('오류', '같은 영업소 항목만 선택해주세요.')
      return
    }

    openConfirm(
      '재계산',
      '해당 월의 영업소 청구수가를 재계산하시겠습니까?\n(선택한 행의 영업소를 기준으로 재산출합니다.)',
      async () => {
        try {
          const result = await recalculateBillingDemands({
            startDt: apiSearchParam.startDt,
            endDt: apiSearchParam.endDt,
            bzoffiCd: bzoffiCds[0] ?? undefined,
          })
          await refreshDemandList()
          openAlert(
            '재계산 완료',
            `신규: ${result.insertedCount}건, 수정: ${result.updatedCount}건, 삭제: ${result.deletedCount}건`
          )
        } catch (error) {
          console.error(error)
        }
      }
    )
  }, [
    checkboxSelection,
    apiSearchParam,
    recalculateBillingDemands,
    refreshDemandList,
    openAlert,
    openConfirm,
  ])

  // 매출전표생성
  const handleRegisterSalesSlip = useCallback(() => {
    if (checkboxSelection.length === 0) {
      openAlert('오류', '먼저 청구내역을 선택해주세요.')
      return
    }

    const hasSalesSlip = checkboxSelection.some(row => row.slstmtNo)
    if (hasSalesSlip) {
      openAlert('오류', '이미 매출전표가 생성된 항목이 포함되어 있습니다.')
      return
    }

    const hasInvalidData = checkboxSelection.some(row => !row.demandId)
    if (hasInvalidData) {
      openAlert('오류', '선택한 항목 중 미청구건이 포함되어 있습니다.')
      return
    }

    openConfirm(
      '매출전표생성 확인',
      '선택하신 항목의 매출전표를 생성 하시겠습니까?',
      async () => {
        setIsSalesSlipSyncing(true)
        setSalesSlipProgress({ current: 0, total: 0 })

        try {
          let finalResult = null as SalesSlipProgress | null

          await customerBillService.registerSalesSlipBatchStream(
            { demandIds: checkboxSelection.map(row => row.demandId!) },
            (event: SalesSlipProgress) => {
              setSalesSlipProgress({
                current: event.current,
                total: event.total,
              })
              if (event.done) finalResult = event
            }
          )

          if (finalResult != null) {
            const fr = finalResult as SalesSlipProgress
            const sentCount = fr.sentCount ?? 0
            const results = fr.results ?? []
            if (sentCount > 0) await refreshDemandList()

            const failedResults = results.filter(r => !r.sent)
            if (failedResults.length > 0) {
              const failDetail = failedResults
                .map(r => {
                  const demand = demandData.find(d => d.demandId === r.demandId)
                  const label = demand?.custNm ?? r.demandId
                  return `• ${label}: ${r.message}`
                })
                .join('\n')
              openAlert(
                '생성 결과',
                `완료: ${sentCount}건 / 실패: ${failedResults.length}건\n\n${failDetail}`
              )
            } else {
              openAlert(
                '생성완료',
                `${sentCount}건 매출전표 생성에 성공하였습니다.`
              )
            }
          }
        } catch (error: any) {
          openAlert('오류', '매출전표 생성 중 오류가 발생했습니다.')
        } finally {
          setIsSalesSlipSyncing(false)
          setSalesSlipProgress({ current: 0, total: 0 })
          setCheckboxSelection([])
        }
      }
    )
  }, [
    checkboxSelection,
    demandData,
    refreshDemandList,
    setCheckboxSelection,
    openAlert,
    openConfirm,
  ])

  const getSalesOfficeLabel = (value: string): string => {
    const foundOption = salesOfficeOptions.find(
      option => option.value === value
    )
    return foundOption ? foundOption.label : ''
  }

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
  //
  // useEffect(() => {
  //   getDemandListDomestic(searchParam)
  // }, [])

  const processedDemandData = useMemo(() => {
    return demandData.map((row, index) => ({
      ...row,
      rowKey: row.demandId || `temp_${row.custCd}_${index}`,
    }))
  }, [demandData])

  const processedRequestData = useMemo(() => {
    return requestData.map(row => ({
      ...row,
      rowKey: `${row.tstReqDt}_${row.tstReqNo}_${row.tstCd}`,
    }))
  }, [requestData])

  // 1. categoryData를 코드-이름 매핑 객체로 변환하는 useMemo 추가
  const categoryNameMap = useMemo(() => {
    const map: Record<string, string> = {}
    categoryData.forEach((item: any) => {
      if (item.tstMediumCateCd) {
        map[item.tstMediumCateCd] = item.cateNm // 또는 실제 카테고리 이름 필드
      }
    })
    return map
  }, [categoryData])

  // 2. 카테고리 이름을 가져오는 헬퍼 함수 추가
  const getCategoryName = useCallback(
    (categoryCode: string): string => {
      return categoryNameMap[categoryCode] || categoryCode
    },
    [categoryNameMap]
  )

  const handleDemandExcelDownload = useCallback(async () => {
    if (processedDemandData.length === 0) {
      openAlert('알림', '다운로드할 데이터가 없습니다.')
      return
    }
    const response =
      await customerBillService.getDomesticDemandExcel(apiSearchParam)
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `청구리스트_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [processedDemandData, apiSearchParam])

  const handleRequestExcelDownload = useCallback(async () => {
    if (!selectedRow || !requestSearchParam) {
      openAlert('알림', '다운로드할 데이터가 없습니다.')
      return
    }
    const startDt = selectedRow.demandId
      ? selectedRow.demandStartDt
      : apiSearchParam.startDt
    const endDt = selectedRow.demandId
      ? selectedRow.demandEndDt
      : apiSearchParam.endDt
    const response = await customerBillService.getRequestExcel({
      custCd: selectedRow.custCd ?? '',
      startDt,
      endDt,
      closingCd: selectedRow.demandId ? 'CLCD_Y' : 'CLCD_N',
      tstReqDivCd: selectedRow.tstReqDivCd ?? undefined,
      crcyCd: selectedRow.crcyCd ?? undefined,
    })
    const url = window.URL.createObjectURL(response.data)
    const a = document.createElement('a')
    a.href = url
    a.download = `의뢰내역_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  }, [processedRequestData, selectedRow, apiSearchParam])

  const listbtns: DataTableTopBtn[] = useMemo(() => {
    const registerBtn: DataTableTopBtn = {
      key: 'add',
      txt: '청구서생성',
      action: modifiedRows => {
        handleRegisterDemand(modifiedRows)
      },
      authorities: ['AU_INM'],
    }
    const recalculateBtn: DataTableTopBtn = {
      key: 'add',
      txt: '청구수가재계산',
      action: () => handleSpecialChargeReCalc(),
      authorities: ['AU_INM'],
    }
    const cancelBtn: DataTableTopBtn = {
      key: 'add',
      txt: '청구서취소',
      action: () => handleCancelDemand(),
      authorities: ['AU_INM'],
    }
    const salesSlipBtn: DataTableTopBtn = {
      key: 'add',
      txt: '매출전표생성',
      action: () => handleRegisterSalesSlip(),
      authorities: ['AU_INM'],
    }
    const excelBtn: DataTableTopBtn = {
      key: 'excel',
      action: () => handleDemandExcelDownload(),
      authorities: ['AU_INM'],
    }

    const chargeRecalcBtn: DataTableTopBtn = {
      key: 'add',
      txt: '수가 재계산',
      action: () => {
        openChargeRecalcDlg({
          data: {
            startDt: apiSearchParam.startDt,
            endDt: apiSearchParam.endDt,
          },
          actions: { refresh: () => refreshDemandList() },
        })
      },
      authorities: ['AU_INM'],
    }

    if (apiSearchParam.clcdYn === 'CLCD_Y') {
      return [cancelBtn, salesSlipBtn, excelBtn]
    }

    return [chargeRecalcBtn, registerBtn, excelBtn]
  }, [
    apiSearchParam.clcdYn,
    handleRegisterDemand,
    handleSpecialChargeReCalc,
    handleCancelDemand,
    handleRegisterSalesSlip,
    handleDemandExcelDownload,
    openChargeRecalcDlg,
    refreshDemandList,
  ])

  const dtColumns: EditorColumnProps[] = useMemo(
    () => [
      {
        header: '청구',
        sortable: true,
        field: '',
        body: (rowData: any) => (rowData.demandId ? 'Y' : 'N'),
        style: { width: '60px' },
      },
      {
        header: '고객코드',
        field: 'custCd',
        sortable: true,
        style: { width: '130px' },
      },
      {
        header: '고객명',
        field: 'custNm',
        sortable: true,
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '영업소',
        field: 'bzoffiCd',
        sortable: true,
        style: { width: '130px' },
        bodyStyle: { textAlign: 'left' },
        body: (rowData: any) => getSalesOfficeLabel(rowData.bzoffiCd),
      },
      {
        header: '청구기준일',
        field: 'demandDt',
        sortable: true,
        style: { width: '130px' },
        body: (rowData: any) => (rowData.demandId ? rowData.demandDt : ''),
      },
      {
        header: '기준수가',
        field: 'stndPrice',
        sortable: true,
        style: { minWidth: '130px' },
        body: (rowData: any) => rowData.stndPrice.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '공급가액',
        field: 'supval',
        sortable: true,
        style: { minWidth: '130px' },
        body: (rowData: any) => rowData.supval.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '부가세액',
        field: 'addtax',
        sortable: true,
        style: { minWidth: '130px' },
        body: (rowData: any) => rowData.addtax.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '청구수가',
        field: 'demandCharge',
        sortable: true,
        style: { minWidth: '150px' },
        body: (rowData: any) => rowData.demandCharge.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '할인금액',
        field: 'salePrice',
        sortable: true,
        style: { minWidth: '130px' },
        body: (rowData: any) =>
          rowData.stndPrice > 0
            ? (rowData.stndPrice - rowData.demandCharge).toLocaleString()
            : 0,
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '할인율',
        field: 'dscntRate',
        sortable: true,

        style: { width: '100px' },
        body: rowData => rowData?.dscntRate.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '생성자',
        field: 'creator',
        sortable: true,

        style: { width: '80px' },
      },
      {
        header: '생성일시',
        field: 'createDtime',
        sortable: true,

        body: (rowData: any) =>
          rowData.createDtime.replace('T', ' ').split('.')[0],
        style: { width: '150px' },
      },
      {
        header: '출력일시',
        sortable: true,

        field: 'invcOutputDtime',
        style: { width: '150px' },
      },
      {
        header: '전표번호',
        field: 'slstmtNo',
        sortable: true,

        style: { width: '130px' },
      },
      {
        header: 'SAP고객코드',
        field: 'sapCustCd',
        sortable: true,
        style: { width: '130px' },
      },
      {
        header: '계산서',
        field: 'billPublYn',
        sortable: true,
        style: { width: '60px' },
        body: rowData => (rowData.billPublYn === true ? 'Y' : 'N'),
      },
      {
        header: '거래처이메일',
        sortable: true,
        field: 'billPicEmaiAddr',
        style: { width: '200px' },
      },
      {
        header: '메모',
        field: 'demandMemo',
        sortable: true,
        style: { minWidth: '150px' },
        bodyStyle: { minWidth: '150px' },
        editorType: 'input',
      },
    ],
    [getSalesOfficeLabel]
  )

  const dtColumns2: ColumnProps[] = useMemo(
    () => [
      {
        header: '의뢰일자',
        field: 'tstReqDt',
        sortable: true,

        style: { width: '130px' },
      },
      {
        header: '의뢰번호',
        field: 'tstReqNo',
        sortable: true,
        style: { width: '130px' },
      },
      {
        header: '의뢰구분',
        field: 'tstReqDivCd',
        sortable: true,
        style: { width: '130px' },
        body: rowData => getSystemCodeName('RQDV', rowData.tstReqDivCd),
      },
      {
        header: '수진자명',
        field: 'patNm',
        sortable: true,
        style: { width: '120px' },
      },
      {
        header: '차트번호',
        field: 'hospChartNo',
        sortable: true,
        style: { width: '130px' },
      },
      {
        header: '재수탁거래처',
        field: 'custNm',
        sortable: true,
        style: { width: '150px' },
      },
      {
        header: '카테고리',
        sortable: true,
        field: 'tstMediumCateCd',
        style: { width: '100px' },
        body: (rowData: any) => getCategoryName(rowData.tstMediumCateCd),
      },
      {
        header: '검사코드',
        sortable: true,
        field: 'tstCd',
        style: { width: '100px' },
      },
      {
        header: '검사항목명',
        sortable: true,
        field: 'tstNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '기준수가',
        sortable: true,
        field: 'stndPrice',
        style: { width: '130px' },
        body: (rowData: any) => (rowData.stndPrice ?? 0).toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '공급가액',
        sortable: true,
        field: 'supval',
        style: { width: '130px' },
        body: (rowData: any) =>
          rowData.closingCd === 'CLCD_Y'
            ? rowData.closingSupval.toLocaleString()
            : rowData.supval.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '부가세액',
        sortable: true,
        field: 'addTax',
        style: { width: '120px' },
        body: (rowData: any) =>
          rowData.closingCd === 'CLCD_Y'
            ? (rowData.closingAddtax ?? 0).toLocaleString()
            : rowData.addTax.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '청구수가',
        field: 'demandCharge',
        sortable: true,
        style: { width: '120px' },
        body: (rowData: any) =>
          rowData.closingCd === 'CLCD_Y'
            ? (rowData.closingSpecialCharge ?? 0).toLocaleString()
            : rowData.demandCharge.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '할인율',
        sortable: true,
        field: 'discountRate',
        body: rowData => rowData.discountRate ?? '',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '등록자ID',
        sortable: true,
        field: 'creator',
        style: { width: '100px' },
      },
      {
        header: '등록일시',
        field: 'createDtime',
        sortable: true,
        body: (rowData: any) =>
          rowData.createDtime.replace('T', ' ').split('.')[0],
        style: { width: '150px' },
      },
      {
        header: '메모',
        field: 'closingMemo',
        style: { minWidth: '150px' },
        bodyStyle: { minWidth: '150px' },
        editorType: 'input',
      },
    ],
    [getCategoryName]
  )

  const handleDemandMemoCellEditComplete = useCallback(
    (event: ColumnEvent) => {
      if (event.field !== 'demandMemo') return
      const row = event.newRowData
      if (!row.demandId) return
      customerBillService
        .updateDemandMemo(row.demandId, {
          demandMemo: event.newValue || null,
        })
        .then(res => {
          setDemandData(prev =>
            prev.map(r =>
              r.demandId === row.demandId
                ? { ...r, demandMemo: res.data.demandMemo ?? undefined }
                : r
            )
          )
        })
        .catch(() => openAlert('오류', '메모 저장에 실패했습니다.'))
    },
    [setDemandData, openAlert]
  )

  const handleRequestClosingMemoCellEditComplete = useCallback(
    (event: ColumnEvent) => {
      console.log(
        '[closingMemo edit] field:',
        event.field,
        'tstItemId:',
        event.newRowData?.tstItemId
      )
      if (event.field !== 'closingMemo') return
      const row = event.newRowData
      if (!row.tstItemId) return
      customerBillService
        .updateRequestClosingMemo(row.tstItemId, {
          closingMemo: event.newValue || null,
        })
        .then(res => {
          setRequestData(prev =>
            prev.map(r =>
              r.tstItemId === row.tstItemId
                ? { ...r, closingMemo: res.data.closingMemo ?? undefined }
                : r
            )
          )
        })
        .catch(() => openAlert('오류', '메모 저장에 실패했습니다.'))
    },
    [setRequestData, openAlert]
  )

  return {
    dtColumns,
    dtColumns2,
    emptyMessage,
    searchParam: apiSearchParam,
    selectedRow,
    processedDemandData,
    processedRequestData,
    requestSearchParam,
    checkboxSelection,
    setCheckboxSelection,
    custCdNmDisplay,
    salesOfficeOptions,
    demandTypeOptions,
    searchValues,
    setSearchFieldValue,
    formik,
    custCdNmAutoCompleteHandleChange,
    handleRowSelected,
    handleSearchChange,
    handleReset,
    submitSearchForm,
    listbtns,
    printPageInputData,
    printPageValue,
    handlePrintPageChange,
    handlePrint,
    handlePreview,
    handleDemandMemoCellEditComplete,
    handleRequestClosingMemoCellEditComplete,
    handleRequestExcelDownload,
    isSalesSlipSyncing,
    salesSlipProgress,
  }
}
