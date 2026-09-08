import {
  DemandRegisterResponse,
  DemandRequest,
  DemandResponse,
  DemandSearchDto,
  DemandSearchFormDto,
  RequestResponse,
  SalesSlipProgress,
} from '@/core/dto/bill/customerBill.dto'
import { ExrtResponse } from '@/core/dto/customer/exrt.dto'
import { MediumCateCdResDto } from '@/core/dto/tst/tstCate.dto'
import { TestItemResponse } from '@/core/dto/tst/tstItem.dto'
import { customerBillService } from '@/core/services/bill/customerBill.service'
import customerService from '@/core/services/customer/customer.service'
import exrtService from '@/core/services/customer/exrt.service'
import tstCateService from '@/core/services/tst/tstCate.service'
import tstItemService from '@/core/services/tst/tstItem.service'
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

export const useOverseasBill = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: DemandSearchFormDto
    searchParam: DemandSearchDto
    custCdNmDisplay: string
  }>({ version: 3 })

  const [selectedRow, setSelectedRow] = useState<DemandResponse | any>(null)
  const [selectedRowKey, setSelectedRowKey] = useState<string | null>(null)
  const [checkboxSelection, setCheckboxSelection] = useState<
    DemandResponse[] | any[]
  >([])
  const [demandData, setDemandData] = useState<DemandResponse[]>([])
  const [requestData, setRequestData] = useState<RequestResponse[] | []>([])
  const [stndDt, setStndDt] = useState<Date | null>(() =>
    dayjs(lastMonth).endOf('month').toDate()
  )
  const [crcyCd, setCrcyCd] = useState<string | null>(null)
  const [exrtData, setExrtData] = useState<ExrtResponse[]>([])
  const [exrtFlag, setExrtFlag] = useState<boolean>(false)
  const [salesOfficeOptions, setSalesOfficeOptions] = useState<
    { label: string; value: string }[]
  >([])
  const [manualExrt, setManualExrt] = useState<string>('')
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')
  const [apiSearchParam, setApiSearchParam] =
    useState<DemandSearchDto>(initialApiValues)
  const [categoryData, setCategoryData] = useState<MediumCateCdResDto[]>([])
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const { openDialog: openChargeRecalcDlg } = useDialog(
    DialogType.ChargeRecalcDlg
  )
  const { useCodeOptions, getSystemCodeName } = useSystemCode(['CLCD', 'CRCY'])
  const demandTypeOptions = useCodeOptions('CLCD')
  const crcyOptions = useCodeOptions('CRCY')
  // 환율 적용 상태를 row별로 관리하는 state
  const [appliedExrtMap, setAppliedExrtMap] = useState<
    Map<
      string,
      {
        exrtId: number
        stndExrt: number
        requestData: RequestResponse[]
      }
    >
  >(new Map())
  // 현재 선택된 row의 임시 환율 적용 값을 저장하는 state
  const [currentExrtValues, setCurrentExrtValues] = useState<{
    convertedAmountSum: number
    convertedSupvalSum: number
    convertedAddtaxSum: number
  } | null>(null)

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

  const { callApi: getRequestList } = useApi({
    api: customerBillService.getRequestListAll,
    onSuccess: data => {
      setRequestData(data)
    },
    onError: () => {
      openAlert('오류', '의뢰내역 조회중 오류가 발생했습니다.')
    },
  })

  const { callApi: getDemandListForeign } = useApi({
    api: customerBillService.getDemandListForeign,
    onSuccess: data => {
      setDemandData(data)
    },
  })

  const refreshDemandList = useCallback(async () => {
    await getDemandListForeign(apiSearchParam)
    setRequestData([])
    setSelectedRow(null)
    setSelectedRowKey(null)
    setCheckboxSelection([])
    setExrtData([])
    setExrtFlag(false)
    setCurrentExrtValues(null)
  }, [apiSearchParam, getDemandListForeign])

  const { callApi: getExrtsBy } = useApi({
    api: exrtService.getExrtsBy,
    onSuccess: data => {
      setExrtData(data)
    },
  })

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

  // row의 고유 키를 생성
  const getRowKey = (row: DemandResponse) => {
    return `${row.custCd}_${row.demandDt}_${row.demandStartDt}_${row.tstReqDivCd ?? ''}_${row.crcyCd ?? ''}`
  }

  const calculateExrtAppliedValues = useCallback(
    (requestDataList: RequestResponse[], stndExrt: number) => {
      const convertedAmountSum = requestDataList.reduce((sum, row) => {
        const convertedAmount = Math.round(row.demandCharge * stndExrt)
        return sum + convertedAmount
      }, 0)

      const convertedSupvalSum = requestDataList.reduce((sum, row) => {
        const convertedSupval = Math.round(row.supval * stndExrt)
        return sum + convertedSupval
      }, 0)

      const convertedAddtaxSum = requestDataList.reduce((sum, row) => {
        const convertedAddtax = Math.round(row.addTax * stndExrt)
        return sum + convertedAddtax
      }, 0)

      return {
        convertedAmountSum,
        convertedSupvalSum,
        convertedAddtaxSum,
      }
    },
    []
  )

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
    getDemandListForeign(params)
    setRequestData([])
    setExrtData([])
    setExrtFlag(false)
    setCheckboxSelection([])
    setSelectedRow(null)
    setSelectedRowKey(null)
  })

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      setSearchValues(draft.values)
      setApiSearchParam(draft.searchParam)
      setCustCdNmDisplay(draft.custCdNmDisplay)
      getDemandListForeign(draft.searchParam)
    } else {
      getDemandListForeign(initialApiValues)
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

  const handleReset = useCallback(() => {
    handleSearchReset()
    setCustCdNmDisplay('')
  }, [handleSearchReset, custCdNmDisplay])

  // 청구서 출력용 formik
  const left = window.screen.width / 2 - 800 / 2
  const top = window.screen.height / 2 - 600 / 2
  const formik = useFormik({
    initialValues: {
      periodType: '',
      demandStartDt: apiSearchParam.startDt,
      demandEndDt: apiSearchParam.endDt,
      directAcctCd: apiSearchParam.custCd,
      bzOfficeCd: apiSearchParam.branchCd,
      custCd: checkboxSelection.map(item => item.custCd),
      tstReqDivCd: '',
      closingCd: '',
      crcyCd: '',
    },
    onSubmit: async () => {
      handlePrint()
    },
  })

  const handlePrint = useCallback(() => {
    if (!checkboxSelection || checkboxSelection.length === 0) {
      openAlert('오류', '청구 리스트를 선택해주세요.')
      return
    }
    const params = new URLSearchParams()
    params.set('custCd', checkboxSelection.map(item => item.custCd).join('_'))
    params.set('startDt', formik.values.demandStartDt)
    params.set('endDt', formik.values.demandEndDt)
    params.set('periodType', formik.values.periodType)
    params.set('closingCd', formik.values.closingCd)
    params.set('tstReqDivCd', formik.values.tstReqDivCd)
    params.set('crcyCd', formik.values.crcyCd)
    window.open(
      `/bill/OverseasInvoicePrint?${params.toString()}`,
      '_blank',
      `width=1200,height=900,left=${left},top=${top}`
    )
  }, [checkboxSelection, formik.values, openAlert, left, top])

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
    formik.setFieldValue('crcyCd', checkboxSelection[0]?.crcyCd ?? '')
  }, [checkboxSelection, apiSearchParam])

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
    async (e: DemandResponse) => {
      const newRowKey = getRowKey(e)
      if (newRowKey === selectedRowKey) return

      setSelectedRowKey(newRowKey)
      setSelectedRow(e)

      // 해당 row에 환율이 적용되어 있는지 확인
      const rowKey = getRowKey(e)
      const appliedExrt = appliedExrtMap.get(rowKey)

      // 환율 적용 여부에 따라 exrtFlag 설정
      setExrtFlag(!!appliedExrt)

      // 환율 적용된 row면 currentExrtValues도 복원
      if (appliedExrt) {
        // 저장된 requestData로 환율 적용 값 재계산
        const calculated = calculateExrtAppliedValues(
          appliedExrt.requestData,
          appliedExrt.stndExrt
        )
        setCurrentExrtValues({
          convertedAmountSum: calculated.convertedAmountSum,
          convertedSupvalSum: calculated.convertedSupvalSum,
          convertedAddtaxSum: calculated.convertedAddtaxSum,
        })
        // 저장된 requestData 복원
        setRequestData(appliedExrt.requestData)
      } else {
        // 환율 적용 안된 row면 초기화
        setCurrentExrtValues(null)
        // API 호출하여 새로운 데이터 가져오기
        await getRequestList({
          custCd: e.custCd ?? '',
          startDt: e.demandId ? e.demandStartDt : apiSearchParam.startDt,
          endDt: e.demandId ? e.demandEndDt : apiSearchParam.endDt,
          closingCd: e?.demandId ? 'CLCD_Y' : 'CLCD_N',
          tstReqDivCd: e.tstReqDivCd ?? undefined,
          crcyCd: e.crcyCd ?? undefined,
        })
      }
    },
    [
      apiSearchParam,
      selectedRowKey,
      appliedExrtMap,
      getRowKey,
      getRequestList,
      calculateExrtAppliedValues,
    ]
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
      ? '선택한 항목 중 매출전표(전표번호)가 생성된 건이 포함되어 있습니다.\n\n전표번호가 있어도 청구서를 완전히 삭제하시겠습니까?'
      : '청구서를 취소 하시겠습니까?'

    openConfirm('취소확인', message, async () => {
      try {
        await Promise.all(
          checkboxSelection.map(row => deleteDemand(row.demandId!))
        )

        await refreshDemandList()
        openAlert('취소완료', '청구서 취소가 완료되었습니다.')
      } catch (error: any) {
        const msg = error.response?.data?.detail || '오류가 발생했습니다.'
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
  // const handleRegisterDemand = useCallback(
  //   (modifiedRows?: ModifiedRows) => {
  //     console.log(modifiedRows)
  //     if (checkboxSelection.length === 0) {
  //       openAlert('오류', '먼저 청구내역을 선택해주세요.')
  //       return
  //     }
  //
  //     const hasInvalidData = checkboxSelection.some(row => row.demandId)
  //     if (hasInvalidData) {
  //       openAlert('오류', '선택한 항목 중 청구완료건이 포함되어 있습니다.')
  //       return
  //     }
  //
  //     openConfirm('생성확인', '청구서를 생성 하시겠습니까?', async () => {
  //       try {
  //         const registerPromises = checkboxSelection.map(async row => {
  //           const modifiedRow = modifiedRows?.updatedRows.find(
  //             (u: any) =>
  //               u.custCd === row.custCd &&
  //               u.demandDt === row.demandDt &&
  //               u.demandStartDt === row.demandStartDt
  //           )
  //
  //           const finalMemo = modifiedRow
  //             ? modifiedRow.demandMemo
  //             : row.demandMemo
  //
  //           const demand: DemandRequest = {
  //             custCd: row.custCd,
  //             demandDt: row.demandDt,
  //             demandStartDt: row.demandStartDt,
  //             demandEndDt: row.demandEndDt,
  //             stndPrice: row.stndPrice.toString(),
  //             supval: row.supval.toString(),
  //             addtax: row.addtax.toString(),
  //             dscntRate: row?.dscntRate?.toString(),
  //             exrtId: exrtFlag ? exrtData[0]?.exrtId : row.exrtId,
  //             stndExrt: exrtFlag ? exrtData[0]?.stndExrt : undefined,
  //             demandCharge: row.demandCharge.toString(),
  //             invcRecpEmailAddr: row.invcRecpEmailAddr,
  //             demandMemo: finalMemo,
  //           } as DemandRequest
  //
  //           const response: DemandRegisterResponse =
  //             await registerDemand(demand)
  //
  //           return {
  //             ...row,
  //             ...response,
  //             demandMemo: finalMemo,
  //           }
  //         })
  //
  //         const updatedResults = await Promise.all(registerPromises)
  //
  //         setDemandData(prevData => {
  //           return prevData.map(originalRow => {
  //             const foundMatch = updatedResults.find(
  //               updated =>
  //                 updated.custCd === originalRow.custCd &&
  //                 updated.demandDt === originalRow.demandDt &&
  //                 updated.demandStartDt === originalRow.demandStartDt
  //             )
  //
  //             if (foundMatch) {
  //               return { ...originalRow, ...foundMatch }
  //             }
  //             return { ...originalRow }
  //           })
  //         })
  //
  //         openAlert('성공', '청구서 생성이 완료되었습니다.')
  //         getDemandListForeign(searchParam)
  //         setRequestData([])
  //       } catch (error) {
  //         console.error('Registration failed:', error)
  //         openAlert('오류', '청구서 생성 중 오류가 발생했습니다.')
  //       }
  //
  //       setExrtFlag(false)
  //       setCheckboxSelection([])
  //     })
  //   },
  //   [checkboxSelection, setDemandData, exrtFlag, setExrtFlag]
  // )

  //Map에서 환율 정보 가져오기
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

      // 환율 적용 여부 확인
      const hasUnappliedExrt = checkboxSelection.some(row => {
        // 원화는 환율 적용 여부 상관 없음
        if (row.crcyCd === 'CRCY_KRW') {
          return false
        }
        const rowKey = getRowKey(row)
        const appliedExrt = appliedExrtMap.get(rowKey)

        // 현재 선택된 row인 경우
        const isSelectedRow =
          selectedRow &&
          row.custCd === selectedRow.custCd &&
          row.demandDt === selectedRow.demandDt &&
          row.demandStartDt === selectedRow.demandStartDt &&
          row.tstReqDivCd === selectedRow.tstReqDivCd &&
          row.crcyCd === selectedRow.crcyCd

        // 현재 선택된 row는 exrtFlag로 확인, 다른 row는 Map으로 확인
        if (isSelectedRow) {
          return !exrtFlag
        } else {
          return !appliedExrt
        }
      })

      if (hasUnappliedExrt) {
        openAlert(
          '오류',
          '환율이 적용되지 않은 항목이 포함되어 있습니다. 먼저 환율을 적용해주세요.'
        )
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

            // 해당 row의 환율 적용 정보 가져오기
            const rowKey = getRowKey(row)
            const appliedExrt = appliedExrtMap.get(rowKey)

            // 해외통화금액: appliedExrt.requestData에 환율변환 전 원래 외화금액이 담겨 있음
            const frgnCrcyAmt =
              row.crcyCd && row.crcyCd !== 'CRCY_KRW' && appliedExrt
                ? appliedExrt.requestData
                    .reduce(
                      (sum: number, item: any) =>
                        sum + (item.demandCharge ?? 0),
                      0
                    )
                    .toString()
                : undefined

            // checkboxSelection은 환율 적용 시점 이전의 참조를 가질 수 있으므로
            // appliedExrtMap에서 직접 KRW 변환값 계산 (stndPrice 포함)
            let computedStndPrice: string
            let computedSupval: string
            let computedAddtax: string
            let computedDemandCharge: string

            if (appliedExrt) {
              const calculated = calculateExrtAppliedValues(
                appliedExrt.requestData,
                appliedExrt.stndExrt
              )
              computedDemandCharge = calculated.convertedAmountSum.toString()
              computedSupval = calculated.convertedSupvalSum.toString()
              computedAddtax = calculated.convertedAddtaxSum.toString()
              const convertedStndPrice = appliedExrt.requestData.reduce(
                (sum: number, item: any) =>
                  sum +
                  Math.round(Number(item.stndPrice) * appliedExrt.stndExrt),
                0
              )
              computedStndPrice = convertedStndPrice.toString()
            } else {
              computedDemandCharge = row.demandCharge.toString()
              computedSupval = row.supval.toString()
              computedAddtax = row.addtax.toString()
              computedStndPrice = row.stndPrice.toString()
            }

            const demand: DemandRequest = {
              custCd: row.custCd,
              demandDt: row.demandDt,
              demandStartDt: row.demandStartDt,
              demandEndDt: row.demandEndDt,
              stndPrice: computedStndPrice,
              supval: computedSupval,
              addtax: computedAddtax,
              dscntRate: row?.dscntRate?.toString(),
              exrtId: appliedExrt ? appliedExrt.exrtId : row.exrtId,
              stndExrt: appliedExrt ? appliedExrt.stndExrt : undefined,
              demandCharge: computedDemandCharge,
              invcRecpEmailAddr: row.invcRecpEmailAddr,
              demandMemo: finalMemo,
              frgnCrcyAmt,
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

        if (successItems.length > 0) {
          setAppliedExrtMap(prevMap => {
            const newMap = new Map(prevMap)
            successItems.forEach(({ row }) => newMap.delete(getRowKey(row)))
            return newMap
          })
          await refreshDemandList()
        }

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
          openAlert('생성완료', '청구서 생성이 완료되었습니다.')
        }

        setExrtFlag(false)
        setCheckboxSelection([])
      })
    },
    [
      checkboxSelection,
      appliedExrtMap,
      selectedRow,
      exrtFlag,
      getRowKey,
      crcyCd,
      calculateExrtAppliedValues,
      refreshDemandList,
    ]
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
              openAlert('생성완료', `매출전표 ${sentCount}건이 생성되었습니다.`)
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

  // 환율적용
  const handleExrt = useCallback(() => {
    if (stndDt === null && crcyCd === null) {
      openAlert('오류', '먼저 환율적용기준일 및 통화코드를 선택해주세요.')
      return
    }

    if (selectedRow.crcyCd === 'CRCY_KRW') {
      openAlert('환율적용 불가', '원화(KRW)는 환율 적용이 필요하지 않습니다.')
      return
    }

    if (requestData.length === 0) {
      openAlert('오류', '먼저 의뢰내역을 불러와주세요.')
      return
    }

    const targetExrt = exrtData?.[0]?.stndExrt ?? Number(manualExrt)

    if (!targetExrt || isNaN(targetExrt) || targetExrt <= 0) {
      openAlert(
        '오류',
        '유효한 환율 데이터가 없습니다. 환율을 직접 입력해주세요.'
      )
      return
    }
    try {
      openConfirm(
        '환율적용 확인',
        '선택하신 날짜와 통화코드로 환율적용을 하시겠습니까?',
        () => {
          const updatedRequestData = requestData.map(item => ({
            ...item,
            exrtPrice: targetExrt?.toString(),
          }))
          setRequestData(updatedRequestData)

          const convertedAmountSum = updatedRequestData.reduce((sum, row) => {
            const convertedAmount = Math.round(row.demandCharge * targetExrt)
            return sum + convertedAmount
          }, 0)

          const convertedSupvalSum = updatedRequestData.reduce((sum, row) => {
            const convertedSupval = Math.round(row.supval * targetExrt)
            return sum + convertedSupval
          }, 0)

          const convertedAddtaxSum = updatedRequestData.reduce((sum, row) => {
            const convertedAddtax = Math.round(row.addTax * targetExrt)
            return sum + convertedAddtax
          }, 0)

          // 현재 row의 환율 적용 값 저장
          setCurrentExrtValues({
            convertedAmountSum,
            convertedSupvalSum,
            convertedAddtaxSum,
          })

          // 환율 적용 정보를 Map에 저장
          if (selectedRow) {
            const rowKey = getRowKey(selectedRow)
            const newMap = new Map(appliedExrtMap)
            newMap.set(rowKey, {
              exrtId: exrtData?.[0]?.exrtId ?? 0,
              stndExrt: targetExrt,
              requestData: updatedRequestData,
            })
            setAppliedExrtMap(newMap)
          }

          setExrtFlag(true)
          openAlert('성공', '모든 항목에 환율이 적용되었습니다.')
        }
      )
    } catch (error) {
      console.error(error)
      openAlert('오류', '먼저 원하시는 날짜와 통화코드를 정해주세요')
    }
  }, [
    stndDt,
    crcyCd,
    exrtData,
    requestData,
    selectedRow,
    appliedExrtMap,
    manualExrt,
  ])

  const getSalesOfficeLabel = (value: string): string => {
    const foundOption = salesOfficeOptions.find(
      option => option.value === value
    )
    return foundOption ? foundOption.label : ''
  }

  useEffect(() => {}, [requestData])

  useEffect(() => {
    if (requestData.length > 0 && requestData[0].crcyCd) {
      setCrcyCd(requestData[0].crcyCd)
    }
  }, [requestData])

  useEffect(() => {
    if (stndDt !== null && crcyCd !== null) {
      getExrtsBy({ stndDt: dayjs(stndDt).format('YYYY-MM-DD'), crcyCd })
    }
  }, [stndDt, crcyCd, selectedRow])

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

  // categoryData를 코드-이름 매핑 객체로 변환하는 useMemo 추가
  const categoryNameMap = useMemo(() => {
    const map: Record<string, string> = {}
    categoryData.forEach((item: any) => {
      if (item.tstMediumCateCd) {
        map[item.tstMediumCateCd] = item.cateNm
      }
    })
    return map
  }, [categoryData])

  // 카테고리 이름을 가져오는 헬퍼 함수 추가
  const getCategoryName = useCallback(
    (categoryCode: string): string => {
      return categoryNameMap[categoryCode] || categoryCode
    },
    [categoryNameMap]
  )

  // const processedDemandData = useMemo(() => {
  //   return demandData.map((row, index) => {
  //     const isSelectedRow =
  //       selectedRow &&
  //       row.custCd === selectedRow.custCd &&
  //       row.demandDt === selectedRow.demandDt &&
  //       row.demandStartDt === selectedRow.demandStartDt
  //
  //     const demandCharge =
  //       isSelectedRow && exrtFlag
  //         ? calculateConvertedAmountSum
  //         : row.demandCharge
  //
  //     const supval =
  //       isSelectedRow && exrtFlag ? calculateConvertedSupvalSum : row.supval
  //
  //     const addtax =
  //       isSelectedRow && exrtFlag ? calculateConvertedAddtaxSum : row.addtax
  //
  //     return {
  //       ...row,
  //       demandCharge,
  //       supval,
  //       addtax,
  //       rowKey: row.demandId || `temp_${row.custCd}_${index}`,
  //     }
  //   })
  // }, [
  //   demandData,
  //   selectedRow,
  //   exrtFlag,
  //   calculateConvertedAmountSum,
  //   calculateConvertedSupvalSum,
  // ])

  const processedDemandData = useMemo(() => {
    return demandData.map(row => {
      const rowKey =
        row.demandId ||
        `${row.custCd}_${row.tstReqDivCd ?? ''}_${row.crcyCd ?? ''}`
      const appliedExrt = appliedExrtMap.get(getRowKey(row))
      const isSelectedRow = selectedRowKey === rowKey

      let demandCharge = row.demandCharge
      let supval = row.supval
      let addtax = row.addtax

      if (isSelectedRow && exrtFlag) {
        // currentExrtValues가 있으면 사용 (환율 적용 버튼 눌렀을 때의 값)
        if (currentExrtValues) {
          demandCharge = currentExrtValues.convertedAmountSum
          supval = currentExrtValues.convertedSupvalSum
          addtax = currentExrtValues.convertedAddtaxSum
        }
        // currentExrtValues가 없으면 원본 데이터 사용
      }
      // 선택되지 않은 row이지만 이전에 환율 적용한 경우
      else if (!isSelectedRow && appliedExrt) {
        const calculated = calculateExrtAppliedValues(
          appliedExrt.requestData,
          appliedExrt.stndExrt
        )
        demandCharge = calculated.convertedAmountSum
        supval = calculated.convertedSupvalSum
        addtax = calculated.convertedAddtaxSum
      }

      return {
        ...row,
        demandCharge,
        supval,
        addtax,
        rowKey,
        hasExrtApplied:
          (isSelectedRow && exrtFlag) || (!isSelectedRow && !!appliedExrt),
      }
    })
  }, [
    demandData,
    selectedRowKey,
    exrtFlag,
    appliedExrtMap,
    currentExrtValues,
    calculateExrtAppliedValues,
    getRowKey,
  ])

  const processedRequestData = useMemo(() => {
    return requestData.map(row => ({
      ...row,
      rowKey: `${row.tstReqDt}_${row.tstReqNo}_${row.tstCd}`,
    }))
  }, [requestData])

  // btnFlag 계산을 useMemo로 변경
  const btnFlag = useMemo(() => {
    if (!selectedRow) return false
    return selectedRow.demandId !== null
  }, [selectedRow])

  // 검색 시 환율 Map 초기화
  useEffect(() => {
    setAppliedExrtMap(new Map())
  }, [apiSearchParam])

  const exrtDataExists = useMemo(() => {
    return exrtData && exrtData.length > 0
  }, [exrtData])

  const displayValue = exrtDataExists
    ? exrtData[0].stndExrt.toString()
    : manualExrt
  const handleDemandExcelDownload = useCallback(async () => {
    if (processedDemandData.length === 0) {
      openAlert('알림', '다운로드할 데이터가 없습니다.')
      return
    }
    const response =
      await customerBillService.getForeignDemandExcel(apiSearchParam)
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
    if (processedRequestData.length === 0) {
      openAlert('알림', '다운로드할 데이터가 없습니다.')
      return
    }
    if (!selectedRow) return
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
      frgnAcctYn: true,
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
      key: 'custom',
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

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '청구',
        field: '',
        body: (rowData: any) => (rowData.demandId ? 'Y' : 'N'),
        style: { width: '60px' },
        sortable: true,
      },
      {
        header: '고객코드',
        field: 'custCd',
        style: { width: '130px' },
        sortable: true,
      },
      {
        header: '고객명',
        field: 'custNm',
        bodyStyle: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '영업소',
        field: 'bzoffiCd',
        style: { width: '130px' },
        bodyStyle: { textAlign: 'left' },
        sortable: true,
        body: (rowData: any) => getSalesOfficeLabel(rowData.bzoffiCd),
      },
      {
        header: '청구기준일',
        field: 'demandDt',
        style: { width: '130px' },
        sortable: true,
        body: (rowData: any) => (rowData.demandId ? rowData.demandDt : ''),
      },
      // {
      //   header: '기준수가',
      //   field: 'stndPrice',
      //   style: { width: '130px' },
      //   body: (rowData: any) => rowData.stndPrice.toLocaleString(),
      //   bodyStyle: { textAlign: 'right' },
      // },
      {
        header: '공급가액',
        field: 'supval',
        style: { minWidth: '130px' },
        sortable: true,
        body: (rowData: any) => rowData.supval.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '부가세액',
        field: 'addtax',
        style: { minWidth: '130px' },
        sortable: true,
        body: (rowData: any) => rowData.addtax.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '청구수가',
        field: 'demandCharge',
        style: { minWidth: '150px' },
        sortable: true,
        body: (rowData: any) => rowData.demandCharge.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '통화코드',
        field: 'crcyCdNm',
        style: { width: '100px' },
        sortable: true,
      },
      {
        header: '해외청구수가',
        field: 'frgnCrcyAmt',
        style: { minWidth: '150px' },
        sortable: true,
        body: (rowData: any) =>
          rowData.frgnCrcyAmt != null
            ? rowData.frgnCrcyAmt.toLocaleString()
            : '',
        bodyStyle: { textAlign: 'right' },
      },
      // {
      //   header: '할인금액',
      //   field: 'salePrice',
      //   style: { width: '100px' },
      //   body: (rowData: any) =>
      //     rowData.stndPrice > 0
      //       ? (rowData.stndPrice - rowData.demandCharge).toLocaleString()
      //       : 0,
      //   bodyStyle: { textAlign: 'right' },
      // },
      // {
      //   header: '할인율',
      //   field: 'dscntRate',
      //   style: { width: '100px' },
      //   body: rowData => rowData?.dscntRate.toLocaleString(),
      //   bodyStyle: { textAlign: 'right' },
      // },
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
        field: 'invcOutputDtime',
        sortable: true,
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
        style: { width: '60px' },
        sortable: true,
        body: rowData => (rowData.billPublYn === true ? 'Y' : 'N'),
      },
      {
        header: '거래처이메일',
        field: 'billPicEmaiAddr',
        sortable: true,
        style: { width: '200px' },
      },
      {
        header: '메모',
        field: 'demandMemo',
        style: { minWidth: '150px' },
        sortable: true,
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
        style: { width: '130px' },
        sortable: true,
      },
      {
        header: '의뢰번호',
        field: 'tstReqNo',
        style: { width: '130px' },
        sortable: true,
      },
      {
        header: '수진자명',
        field: 'patNm',
        style: { width: '120px', textAlign: 'left' },
        sortable: true,
      },
      {
        header: '차트번호',
        field: 'hospChartNo',
        style: { width: '130px' },
        sortable: true,
      },
      {
        header: '카테고리',
        field: 'tstMediumCateCd',
        sortable: true,

        style: { width: '100px' },
        body: (rowData: any) => {
          const categoryName = getCategoryName(rowData.tstMediumCateCd)
          // 문자열이 아니면 코드 그대로 표시
          return typeof categoryName === 'string'
            ? categoryName
            : rowData.tstMediumCateCd || '-'
        },
      },
      {
        header: '검사코드',
        field: 'tstCd',
        style: { width: '100px' },
        sortable: true,
      },
      {
        header: '검사항목명',
        field: 'tstNm',
        bodyStyle: { textAlign: 'left' },
        sortable: true,
      },
      // {
      //   header: '기준수가',
      //   field: 'stndPrice',
      //   style: { width: '130px' },
      //   body: (rowData: any) => (rowData.stndPrice ?? 0).toLocaleString(),
      //   bodyStyle: { textAlign: 'right' },
      // },
      {
        header: '통화코드',
        field: 'crcyCd',
        body: (rowData: any) => getSystemCodeName('CRCY', rowData.crcyCd),
        sortable: true,
      },
      {
        header: '계약단가',
        field: 'demandCharge',
        body: (rowData: any) => rowData.demandCharge.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
        sortable: true,
      },
      {
        header: '공급가액',
        field: 'supval',
        style: { width: '130px' },
        bodyStyle: { textAlign: 'right' },
        body: rowData => rowData.supval.toLocaleString(),
        sortable: true,
      },
      {
        header: '적용환율',
        field: 'stndExrt',
        body: rowData =>
          rowData.exrtPrice ? rowData.exrtPrice.toLocaleString() : 0,
        bodyStyle: { textAlign: 'right' },
        sortable: true,
      },
      {
        header: '마감 계약단가(원화)',
        field: 'closingSpecialCharge',
        bodyStyle: { textAlign: 'right' },
        sortable: true,
        body: rowData => {
          if (rowData.closingSpecialCharge !== 0) {
            return rowData.closingSpecialCharge.toLocaleString()
          }
          const rowKey = `${rowData.tstReqDt}_${rowData.tstReqNo}_${rowData.tstCd}`
          const appliedExrt = appliedExrtMap.get(
            selectedRow ? getRowKey(selectedRow) : ''
          )
          const stndExrt =
            appliedExrt?.stndExrt ??
            exrtData?.[0]?.stndExrt ??
            Number(manualExrt)

          if (!exrtFlag || !stndExrt || isNaN(stndExrt) || stndExrt <= 0) {
            return '환율 적용 전'
          }
          const convertedAmount = Math.round(rowData.demandCharge * stndExrt)
          return convertedAmount.toLocaleString()
        },
      },
      {
        header: '마감 공급가(원화)',
        field: 'closingSupval',
        style: { width: '130px' },
        sortable: true,
        bodyStyle: { textAlign: 'right' },
        body: rowData => {
          if (rowData.closingSupval) {
            return rowData.closingSupval.toLocaleString()
          }
          const appliedExrt = appliedExrtMap.get(
            selectedRow ? getRowKey(selectedRow) : ''
          )
          const stndExrt =
            appliedExrt?.stndExrt ??
            exrtData?.[0]?.stndExrt ??
            Number(manualExrt)

          if (!exrtFlag || !stndExrt || isNaN(stndExrt) || stndExrt <= 0) {
            return '환율 적용 전'
          }
          const convertedAmount = Math.round(rowData.supval * stndExrt)
          return convertedAmount.toLocaleString()
        },
      },
      // {
      //   header: '할인율',
      //   field: 'discountRate',
      //   body: rowData => rowData.discountRate ?? 0,
      //   style: { width: '120px' },
      // },
      {
        header: '등록자ID',
        field: 'creator',
        sortable: true,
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
        sortable: true,
        field: 'closingMemo',
        style: { minWidth: '150px' },
        bodyStyle: { minWidth: '150px' },
        editorType: 'input',
      },
    ],
    [
      getSystemCodeName,
      getCategoryName,
      exrtData,
      exrtFlag,
      manualExrt,
      appliedExrtMap,
      selectedRow,
      getRowKey,
    ]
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
    checkboxSelection,
    stndDt,
    crcyCd,
    exrtData,
    setExrtData,
    setCheckboxSelection,
    setStndDt,
    setCrcyCd,
    custCdNmDisplay,
    salesOfficeOptions,
    demandTypeOptions,
    crcyOptions,
    searchValues,
    setSearchFieldValue,
    formik,
    custCdNmAutoCompleteHandleChange,
    handleRowSelected,
    handleExrt,
    handleSearchChange,
    handleReset,
    submitSearchForm,
    listbtns,
    btnFlag,
    exrtDataExists,
    displayValue,
    setManualExrt,
    manualExrt,
    handlePrint,
    handleDemandMemoCellEditComplete,
    handleRequestClosingMemoCellEditComplete,
    handleRequestExcelDownload,
    isSalesSlipSyncing,
    salesSlipProgress,
  }
}
