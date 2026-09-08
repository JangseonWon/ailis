import { FormBtn } from '@/components'
import {
  CollectionBillDetailResponse,
  CollectionBillResponse,
  CollectionLedgerResponse,
  CollectionLedgerTransaction,
  CollectionSendProgress,
  RegisterCollectionCommand,
  SendCollectionToErpCommand,
  UpdateCollectionCommand,
  bankDepositResponse,
  cardPaymentResponse,
} from '@/core/dto/bill/collection.dto'
import { EditorColumnProps } from '@/core/dto/shared/shared.dto'
import { collectionService } from '@/core/services/bill/collection.service'
import chargeService from '@/core/services/customer/charge.service'
import businessCodeService from '@/core/services/system/businessCode.service'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

// 날짜 컨버팅
const toYmdString = (date: Date) => {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}
const initialValues: RegisterCollectionCommand = {
  custCd: '',
  colbillDt: '',
  payMethodCd: '',
  payAmt: 0,
  cardPayId: '',
  cardApprNo: '',
  cardNo: '',
  cardBillNo: '',
  bankDepositId: '',
  accountYear: '',
  instlMonth: '',
  cardCompNm: '',
  closingCd: 'CLCD_N',
  surecpSlstmtNo: '',
  advreceYn: false,
  remark: '',
}
type CardBankOption = {
  label: string
  value: string
  currencyCd?: string
}

export const useCustomerTransaction = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: {
      startDt: string
      endDt: string
      custCd: string
      bzoffiCd: string
      closingCd: string
    }
    searchParam: {
      startDt: string
      endDt: string
      custCd: string
      bzoffiCd: string
      closingCd: string
    }
    directAcctDisplay: string
  }>({ version: 1 })

  const [refreshKey, setRefreshKey] = useState(0)
  const [directAcctDisplay, setDirectAcctDisplay] = useState('') // 직접거래처 자동완성 display 상태 관리
  const [custCdSelect, setCustCdSelect] = useState('') // 직접거래처(코드) 자동완성  상태 관리
  const [custNm, setCustNm] = useState('') //직접거래처(이름) 상태 관리
  const [custCd, setCustCd] = useState('') //고객코드 상태관리
  const { getSystemCodeName, useCodeOptions } = useSystemCode(['PMMT'])
  const [salesOfficeOptions, setSalesOfficeOptions] = useState<any[]>([]) // 영업소 options
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)
  const [editMode, setEditMode] = useState<boolean>(false) // 수정모드
  const [ledger, setLedger] = useState<CollectionLedgerResponse | null>(null) // 거래내역 리스트
  const [transactions, setTransactions] = useState<
    CollectionLedgerTransaction[]
  >([])
  const [selectedColBill, setSelectedColBill] =
    useState<CollectionBillResponse | null>(null) // 선택된 입금 목록 리스트의 행
  const [checkboxSelection, setCheckBoxSelection] = useState<
    CollectionBillResponse[]
  >([])
  const [cardModalData, setCardModalData] =
    useState<cardPaymentResponse | null>(null)
  const [bankModalData, setBankModalData] =
    useState<bankDepositResponse | null>(null)
  const [cardBankOptions, setCardBankOptions] = useState<CardBankOption[]>([])
  const [cardOutAmt, setCardOutAmt] = useState<number>(0) // 카드 미정산 금액
  const [bankOutAmt, setBankOutAmt] = useState<number | undefined>(0) // 은행 미정산 금액
  const [bankInfoMap, setBankInfoMap] = useState<Record<string, string>>({}) // accountNo → 은행명 레이블

  // 거래내역 날짜 필터 (기본: 이번 달 말일 기준 최근 6개월)
  const [ledgerEndDt, setLedgerEndDt] = useState<Date>(() => {
    const d = new Date()
    d.setMonth(d.getMonth() + 1, 0)
    return d
  })
  const [ledgerStartDt, setLedgerStartDt] = useState<Date>(() => {
    const d = new Date()
    d.setMonth(d.getMonth() + 1, 0)
    d.setMonth(d.getMonth() - 6)
    return d
  })

  // 분배 내역 모달 상태 (드릴다운용)
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const [detailModalData, setDetailModalData] = useState<
    CollectionBillDetailResponse[]
  >([])
  const [detailModalLoading, setDetailModalLoading] = useState(false)
  const [detailModalMeta, setDetailModalMeta] =
    useState<CollectionBillResponse | null>(null)

  // 다중 선택
  const payMethodCdOption = useCodeOptions('PMMT')

  const getSalesOfficeLabel = (value: string): string => {
    const foundOption = salesOfficeOptions.find(
      option => option.value === value
    )
    return foundOption ? foundOption.label : ''
  }

  // ====== api 선언 영역 ======
  // 영업소 목록 조회 api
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
        setSalesOfficeOptions([{ label: '전체', value: '' }, ...options])
      } catch (error) {
        console.error('영업소 조회 실패 : ', error)
      }
    }
    fetchSalesOffices()
  }, [])

  useEffect(() => {
    businessCodeService
      .getBzValByCateCd('BANKINFO')
      .then(res => {
        const map: Record<string, string> = {}
        res.data.forEach(item => {
          if (item.itemVal01) {
            map[item.itemVal01] = item.itemVal02 ?? ''
          }
        })
        setBankInfoMap(map)
      })
      .catch(() => {})
  }, [])

  const { callApi: createColBill } = useApi({
    api: collectionService.registerPaymnet,
    onSuccess: () => {
      // setCustCd('')
      openAlert('생성 완료', '입금 내역이 생성되었습니다.')
      setRefreshKey(prevState => prevState + 1)
      // formik.resetForm({ values: initialValues })
      // setCheckBoxSelection([])
      // setCustNm('')
      // setTransactions([])
      // setLedger(null)
      handleResetForm()
    },
  })
  const { callApi: updateColbill } = useApi<
    { colbillId: string; request: UpdateCollectionCommand },
    CollectionBillResponse
  >({
    api: collectionService.updateColbill,
    onSuccess: () => {
      openAlert('수정 완료', '입금 내역이 수정되었습니다.')
      setRefreshKey(prevState => prevState + 1)
      formik.resetForm({ values: initialValues })
      setSelectedColBill(null)
      setTransactions([])
      setCheckBoxSelection([])
    },
  })

  const { callApi: deleteColBill } = useApi({
    api: collectionService.deleteCollectionBill,
    onSuccess: () => {
      setRefreshKey(prevState => prevState + 1)
      formik.resetForm({ values: initialValues })
      setSelectedColBill(null)
      setCheckBoxSelection([])
    },
  })

  const { callApi: getColLedger } = useApi({
    api: collectionService.getCollectionLedger,
    onSuccess: data => {
      setLedger(data)
      setTransactions(data.transactions)
    },
  })

  const { callApi: getCardBankCompNm } = useApi({
    api: businessCodeService.getBzValByCateCd,
    onSuccess: data => {
      // 옵션 형태로 변환
      // const options = data.map((item: any) => ({
      //   label: item.itemVal01, // cardCompNm
      //   value: item.itemVal02, // cardCompCd
      // }))

      const options = data.map((item: any) => ({
        label:
          formik.values.payMethodCd === 'PMMT_DP' // 은행입금
            ? `${item.itemVal01 ?? ''}(${item.itemVal02 ?? ''} ${item.itemVal05.slice(-3) ?? ''})`
            : item.itemVal01, // 나머지
        value:
          formik.values.payMethodCd === 'PMMT_DP' // 은행입금
            ? (item.itemVal04 ?? '')
            : item.itemVal02, // 나머지
        currencyCd: (item.itemVal05 ?? '').slice(-3),
      }))

      setCardBankOptions([
        { label: '선택', value: '', currencyCd: '' },
        ...options,
      ])
    },
  })

  const [isErpSending, setIsErpSending] = useState(false)
  const [erpSendProgress, setErpSendProgress] = useState({
    current: 0,
    total: 0,
  })

  const { callApi: setColbillClosingCd } = useApi<
    { colbillId: string; closingCd: string },
    CollectionBillResponse
  >({
    api: collectionService.setColbillClosing,
  })

  // 드릴다운: 입금목록/거래내역에서 특정 colbill의 분배 내역 조회
  const handleOpenDetailModal = useCallback(
    async (row: CollectionBillResponse) => {
      setDetailModalMeta(row)
      setDetailModalVisible(true)
      setDetailModalLoading(true)
      setDetailModalData([])
      try {
        const res = await collectionService.getColbillDetails(
          row.colbillId as string
        )
        setDetailModalData(res.data)
      } catch (e) {
        openAlert('오류', '분배 내역 조회에 실패했습니다.')
      } finally {
        setDetailModalLoading(false)
      }
    },
    [openAlert]
  )

  //모달 선언
  const { openDialog: cardHistoryDialog } = useDialog(DialogType.CardHistoryDlg)
  const { openDialog: bankHistoryDialog } = useDialog(DialogType.BankHistoryDlg)
  // 검색 폼 선언
  const lastMonth = dayjs().subtract(1, 'month')

  const searchForm = useSearchForm(
    {
      startDt: lastMonth.startOf('month').format('YYYY-MM-DD'),
      endDt: lastMonth.endOf('month').format('YYYY-MM-DD'),
      custCd: '',
      bzoffiCd: '',
      closingCd: '',
    },
    () => {
      setRefreshKey(prevState => prevState + 1)
    }
  )

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(() => {
    const draft = getDraft()
    if (draft) {
      searchForm.setValues(draft.values)
      searchForm.setSearchParams(draft.searchParam)
      setDirectAcctDisplay(draft.directAcctDisplay)
    }
    isDraftReadyRef.current = true
  }, [])

  useEffect(() => {
    if (!isDraftReadyRef.current) return
    saveDraft({
      values: searchForm.values,
      searchParam: searchForm.searchParam,
      directAcctDisplay,
    })
  }, [searchForm.values, searchForm.searchParam, directAcctDisplay, saveDraft])

  // formik 선언
  const formik = useFormik({
    initialValues,
    enableReinitialize: true,
    onSubmit: values => {
      if (selectedColBill?.closingCd === 'CLCD_Y') {
        openAlert('수정 불가', '마감 된 데이터는 수정하실 수 없습니다.')
        return
      }

      const payload: RegisterCollectionCommand = {
        ...values,
        colbillDt: values.colbillDt
          ? typeof values.colbillDt === 'string'
            ? values.colbillDt
            : toYmdString(new Date(values.colbillDt))
          : toYmdString(new Date()),
        closingCd: 'CLCD_N',
      }
      if (editMode) {
        openConfirm(
          '수정 확인',
          '입금 내역을 수정하시겠습니까?',
          async () =>
            await updateColbill({
              colbillId: selectedColBill!.colbillId,
              request: payload as UpdateCollectionCommand,
            })
        )
        return
      }
      // 카드 결제인 경우와 은행 입금인 경우를 구분
      const isCardPayment = payload.payMethodCd === 'PMMT_CD' // 카드 결제 코드 확인 필요
      const isBankDeposit = payload.payMethodCd === 'PMMT_DP' // 은행 입금 코드 확인 필요

      if (isCardPayment && !payload.advreceYn && payload.payAmt > cardOutAmt) {
        openAlert('오류', '미정산 금액보다 더 큰 금액은 입력될 수 없습니다.')
        return
      }

      if (
        isBankDeposit &&
        !payload.advreceYn &&
        bankOutAmt != null &&
        payload.payAmt > bankOutAmt
      ) {
        openAlert('오류', '미정산 금액보다 더 큰 금액은 입력될 수 없습니다.')
        return
      }
      openConfirm(
        '생성 확인',
        '입금 내역을 생성하시겠습니까?',
        async () => await createColBill(payload)
      )
    },
  })

  const closingOptions = [
    { label: '전체', value: '' },
    { label: '마감 전', value: 'CLCD_N' },
    { label: '마감 후', value: 'CLCD_Y' },
  ]

  // 검색 파라미터
  const mergedSearchParam = useMemo(() => {
    const params: any = {
      _refreshKey: refreshKey,
    }
    if (searchForm.searchParam.startDt) {
      params.startDt = toYmdString(new Date(searchForm.searchParam.startDt))
    } else {
      params.startDt = toYmdString(new Date())
    }
    if (searchForm.searchParam.endDt) {
      params.endDt = toYmdString(new Date(searchForm.searchParam.endDt))
    } else {
      params.endDt = toYmdString(new Date())
    }
    if (searchForm.searchParam.bzoffiCd) {
      params.bzoffiCd = searchForm.searchParam.bzoffiCd
    }
    if (searchForm.searchParam.custCd) {
      params.custCd = searchForm.searchParam.custCd
    }
    if (searchForm.searchParam.closingCd) {
      params.closingCd = searchForm.searchParam.closingCd
    }

    return params
  }, [searchForm.searchParam, refreshKey])

  // ====== 핸들러 선언 영역 ======

  // 검색 핸들러
  const handleSearch = () => {
    handleResetForm()
    return searchForm.submitForm()
  }

  const handleResetSearch = useCallback(() => {
    searchForm.handleReset()
    setRefreshKey(prevState => prevState + 1)
  }, [searchForm])

  // 모달 핸들러
  const handleOpenCardHistoryDlg = () => {
    cardHistoryDialog({
      data: {
        initialSelected: cardModalData,
        isEdit: editMode,
        selectedData: {
          colbillDt: selectedColBill?.colbillDt,
          cardAppNo: selectedColBill?.cardApprNo,
        },
      },
      actions: {
        onCloseWithSelected: (selectedTrans: cardPaymentResponse) => {
          formik.setFieldValue('cardPayId', selectedTrans.cardPayId)
          formik.setFieldValue('cardCompCd', selectedTrans.cardCompCd ?? '')
          formik.setFieldValue('cardCompNm', selectedTrans.cardCompNm ?? '')
          formik.setFieldValue('cardApprNo', selectedTrans.cardApprNo)
          formik.setFieldValue('instlMonth', selectedTrans.instlMonth)
          formik.setFieldValue('cardBillNo', selectedTrans.cardBillNo)
          formik.setFieldValue('cardNo', selectedTrans.cardNo)
          formik.setFieldValue('payAmt', selectedTrans.outamt)
          formik.setFieldValue('colbillDt', selectedTrans.payDt)

          setCardOutAmt(selectedTrans.outamt)
          setCardModalData(selectedTrans)
        },
      },
    })
  }
  const handleOpenBankHistoryDlg = () => {
    bankHistoryDialog({
      data: {
        initialSelected: bankModalData,
        isEdit: editMode,
        parentStartDt: searchForm.values.startDt,
        parentEndDt: searchForm.values.endDt,
        selectedData: {
          colbillDt: selectedColBill?.colbillDt,
          cardAppNo: selectedColBill?.cardApprNo,
        },
      },
      actions: {
        onCloseWithSelected: (selectedTrans: bankDepositResponse) => {
          formik.setFieldValue('bankDepositId', selectedTrans.bankDepositId)
          formik.setFieldValue('accountYear', selectedTrans.accountYear)
          formik.setFieldValue('surecpSlstmtNo', selectedTrans.surecpSlstmtNo)
          formik.setFieldValue('payAmt', selectedTrans.outamt)
          formik.setFieldValue('colbillDt', selectedTrans.depositDt)

          setBankOutAmt(selectedTrans.outamt)
        },
      },
    })
  }

  // 입금내역 삭제 핸들러
  const handleDeleteColbill = useCallback(async () => {
    if (!checkboxSelection || checkboxSelection.length === 0) {
      openAlert('알림', '삭제할 항목을 선택해주세요.')
      return
    }
    if (checkboxSelection.some((row: CollectionBillResponse) => row.sendYn)) {
      openAlert('오류', '이미 SAP 전송된 내역은 삭제할 수 없습니다.')
      return
    }
    const closedRows = checkboxSelection.filter(
      (row: CollectionBillResponse) => row.closingCd === 'CLCD_Y'
    )
    const extraMsg =
      closedRows.length > 0
        ? `\n(마감된 ${closedRows.length}건은 마감 취소 후 삭제됩니다.)`
        : ''
    openConfirm(
      '삭제 확인',
      `선택한 ${checkboxSelection.length}개의 입금 내역을 삭제하시겠습니까?${extraMsg}`,
      async () => {
        try {
          if (closedRows.length > 0) {
            await Promise.all(
              closedRows.map((row: CollectionBillResponse) =>
                setColbillClosingCd({
                  colbillId: row.colbillId,
                  closingCd: 'CLCD_N',
                })
              )
            )
          }
          await Promise.all(
            checkboxSelection.map((row: CollectionBillResponse) =>
              deleteColBill(row.colbillId)
            )
          )
          setRefreshKey(prevState => prevState + 1)
          setCheckBoxSelection([])
          setSelectedColBill(null)
          formik.resetForm({ values: initialValues })
          openAlert('성공', '선택된 입금 내역 삭제에 성공하였습니다.')
        } catch (error) {
          openAlert('오류', '입금 내역 삭제 중 오류가 발생하였습니다.')
        }
      }
    )
  }, [
    checkboxSelection,
    setColbillClosingCd,
    deleteColBill,
    openConfirm,
    openAlert,
    formik,
  ])

  // 셀렉트 박스 핸들러
  const handleSelectChange = useCallback(
    (fieldName: string) => (e: { value: any }) => {
      formik.setFieldValue(fieldName, e.value || null)
    },
    [formik]
  )
  // row 선택 핸들러
  const handleSelectionChange = useCallback((e: any) => {
    setSelectedColBill(e.value)
    setEditMode(true)
  }, [])

  // 직접거래처 자동 완성 핸들러
  const handleAcctAutoComp = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setDirectAcctDisplay(
          `${e.selectedItem.custCd}-${e.selectedItem.custNm}`
        )
        searchForm.setFieldValue('custCd', e.selectedItem.custCd)
      } else {
        setDirectAcctDisplay(e.value)
        searchForm.setFieldValue('custCd', e.value)
      }
    },
    [searchForm]
  )

  // 고객코드 자동 완성 핸들러
  const handleCustCdAutoSelect = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setCustCdSelect(`${e.selectedItem.custCd}`)
        setCustNm(`${e.selectedItem.custNm}`)
        setCustCd(`${e.selectedItem.custCd}`)
        formik.setFieldValue('custCd', e.selectedItem.custCd)
      } else {
        setCustCdSelect(e.value)
        formik.setFieldValue('custCd', e.value)
      }
    },
    [formik]
  )
  // 입금 구분 선택 시 카드/은행 회사 명 및 코드 핸들러
  const handleCardBankSelect = useCallback(
    (e: { value: any }) => {
      const selectedOption = cardBankOptions.find(
        option => option.value === e.value
      )
      if (selectedOption) {
        formik.setFieldValue('cardCompCd', selectedOption.value) // value를 cardCompCd에
        formik.setFieldValue('cardCompNm', selectedOption.label) // label을 cardCompNm에
      } else {
        formik.setFieldValue('cardCompCd', '')
        formik.setFieldValue('cardCompNm', '')
      }
    },
    [formik, cardBankOptions]
  )

  // SAP 전송 핸들러
  const handleSendToErp = useCallback(async () => {
    if (!checkboxSelection || checkboxSelection.length === 0) {
      openAlert('알림', '전송할 항목을 선택해주세요.')
      return
    }
    const openRows = checkboxSelection.filter(
      (row: CollectionBillResponse) => row.closingCd === 'CLCD_N'
    )
    const extraMsg =
      openRows.length > 0
        ? `\n(마감되지 않은 ${openRows.length}건은 마감 후 전송됩니다.)`
        : ''
    openConfirm(
      '전송 확인',
      `선택한 ${checkboxSelection.length}개의 입금 내역을 SAP로 전송하시겠습니까?${extraMsg}`,
      async () => {
        try {
          if (openRows.length > 0) {
            await Promise.all(
              openRows.map((row: CollectionBillResponse) =>
                setColbillClosingCd({
                  colbillId: row.colbillId,
                  closingCd: 'CLCD_Y',
                })
              )
            )
          }

          setIsErpSending(true)
          setErpSendProgress({ current: 0, total: 0 })

          let finalResult = null as CollectionSendProgress | null

          await collectionService.sendCollectionToErpStream(
            { colbillIds: checkboxSelection.map(row => row.colbillId) },
            (event: CollectionSendProgress) => {
              setErpSendProgress({
                current: event.current,
                total: event.total,
              })
              if (event.done) finalResult = event
            }
          )

          if (finalResult != null) {
            const fr = finalResult as CollectionSendProgress
            const sentCount = fr.sentCount ?? 0
            const results = fr.results ?? []

            setRefreshKey(prevState => prevState + 1)

            const failed = results.filter(r => !r.sent)
            if (failed.length === 0) {
              openAlert(
                '전송 완료',
                `${sentCount}건 SAP 전송이 완료되었습니다.`
              )
            } else if (sentCount === 0) {
              openAlert('SAP 전송 실패', failed.map(r => r.message).join('\n'))
            } else {
              openAlert(
                '일부 전송 실패',
                `성공 ${sentCount}건 / 실패 ${failed.length}건\n` +
                  failed.map(r => `• ${r.message}`).join('\n')
              )
            }
          }
        } catch (error) {
          openAlert('오류', 'SAP 전송 처리 중 오류가 발생하였습니다.')
        } finally {
          setIsErpSending(false)
          setErpSendProgress({ current: 0, total: 0 })
        }
      }
    )
  }, [checkboxSelection, setColbillClosingCd, openConfirm, openAlert])

  const handleResetForm = useCallback(() => {
    formik.resetForm({ values: initialValues })
    setEditMode(false)
    setCustNm('')
    setCustCd('')
    setCustCdSelect('')
    setSelectedColBill(null)
    setTransactions([])
    setLedger(null)
    setCardOutAmt(0)
    setBankOutAmt(0)
  }, [
    formik,
    editMode,
    selectedColBill,
    transactions,
    custCd,
    custNm,
    cardOutAmt,
    bankOutAmt,
  ])

  useEffect(() => {
    if (!selectedColBill) {
      setEditMode(false)
      setLedger(null)
      setCustCdSelect('')
      setCustNm('')
      setCustCd('')
      return
    }

    setEditMode(true)
    formik.resetForm({ values: selectedColBill })

    // 자동완성 필드 상태 업데이트
    setCustCdSelect(selectedColBill.custCd || '')
    setCustNm(selectedColBill.custNm || '')

    getColLedger({
      custCd: selectedColBill!.custCd,
      startDt: toYmdString(ledgerStartDt),
      endDt: toYmdString(ledgerEndDt),
    })
  }, [selectedColBill])

  // advreceYn 변경 시 데이터 리셋
  useEffect(() => {
    if (formik.values.payMethodCd === 'PMMT_DP') {
      // 선수금인 경우 카드수금정보 리셋
      formik.setFieldValue('cardPayId', '')
      formik.setFieldValue('cardApprNo', '')
      formik.setFieldValue('cardNo', '')
      formik.setFieldValue('cardBillNo', '')
      setCardOutAmt(0)
      setCardModalData(null)
    } else if (formik.values.payMethodCd === 'PMMT_CD') {
      // 선수금 아닌 경우 통장수금정보 리셋
      formik.setFieldValue('bankDepositId', '')
      formik.setFieldValue('accountYear', '')
      formik.setFieldValue('surecpSlstmtNo', '')
      formik.setFieldValue('colbillDt', '')
      setBankOutAmt(0)
      setBankModalData(null)
    } else {
      formik.setFieldValue('cardPayId', '')
      formik.setFieldValue('cardApprNo', '')
      formik.setFieldValue('cardNo', '')
      formik.setFieldValue('cardBillNo', '')
      setCardOutAmt(0)
      setCardModalData(null)
      formik.setFieldValue('bankDepositId', '')
      formik.setFieldValue('accountYear', '')
      formik.setFieldValue('surecpSlstmtNo', '')
      formik.setFieldValue('colbillDt', '')
      setBankOutAmt(0)
      setBankModalData(null)
    }
  }, [
    formik.values.payMethodCd,
    cardModalData,
    bankModalData,
    cardOutAmt,
    bankOutAmt,
  ])

  useEffect(() => {
    if (formik.values.payMethodCd == 'PMMT_DP') {
      getCardBankCompNm('BANKINFO')
    }
    if (formik.values.payMethodCd == 'PMMT_CD') {
      getCardBankCompNm('CARDINFO')
    } else setCardBankOptions([])
  }, [formik.values.payMethodCd])

  // 재조회 시 초기화
  useEffect(() => {
    setSelectedColBill(null)
    setCheckBoxSelection([])
    formik.resetForm({ values: initialValues })
    setLedger(null)
    setTransactions([])
    setEditMode(false)
    setCardModalData(null)
    setBankModalData(null)
    setCustCdSelect('')
    setCustNm('')
  }, [searchForm.searchParam])

  useEffect(() => {
    if (!custCd) {
      setLedger(null)
      setTransactions([])
      return
    }
    getColLedger({
      custCd,
      startDt: toYmdString(ledgerStartDt),
      endDt: toYmdString(ledgerEndDt),
    })
  }, [custCd, ledgerStartDt, ledgerEndDt])
  // ====== 컬럼 및 버튼 리스트 ======
  // 거래 내역 컬럼
  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '기준일자',
        field: 'colbillDt',
        style: { width: '110px' },
      },
      {
        header: '고객코드',
        field: 'custCd',
        style: { width: '100px' },
      },
      {
        header: '고객명',
        field: 'custNm',
        style: { width: '120px' },
        body: (rowData: CollectionLedgerTransaction) => rowData.custNm ?? '-',
      },
      {
        header: '대표/부속',
        field: 'isRprs',
        style: { width: '80px', textAlign: 'center' },
        bodyStyle: { textAlign: 'center' },
        body: (rowData: CollectionLedgerTransaction) =>
          rowData.isRprs ? '대표' : '부속',
      },
      {
        header: '청구/수금',
        field: 'division',
        style: { width: '90px' },
      },
      {
        header: '구분',
        field: 'division',
        style: { width: '80px' },
        body: selectedColBill?.advreceYn ? '선수금' : '일반',
      },
      {
        header: '청구액',
        field: 'demandAmt',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
        body: (rowData: CollectionLedgerTransaction) =>
          (rowData.demandAmt ?? 0).toLocaleString(),
      },
      {
        header: '입금액',
        field: 'collectAmt',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
        body: (rowData: CollectionLedgerTransaction) =>
          (rowData.collectAmt ?? 0).toLocaleString(),
      },
      {
        header: '잔고',
        field: 'balance',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
        body: (rowData: CollectionLedgerTransaction) =>
          (rowData.balance ?? 0).toLocaleString(),
      },
      {
        header: '수금항목명',
        field: 'colbillItemNm',
        style: { width: '90px' },
        body: (rowData: CollectionLedgerTransaction) =>
          rowData.colbillItemNm === '청구' ? '' : (rowData.colbillItemNm ?? ''),
      },
    ],
    [selectedColBill?.advreceYn]
  )
  // 입금 목록 컬럼
  const dtColumns2: EditorColumnProps[] = useMemo(
    () => [
      // {
      //   selectionMode: 'multiple',
      //   style: { width: '25px' },
      // },
      {
        header: '국내/해외',
        field: 'frgnAcctYn',
        body: (rowData: CollectionBillResponse) =>
          rowData.frgnAcctYn ? '해외' : '국내',
        sortable: true,
      },
      {
        header: '영업소',
        field: 'bzoffiCd',
        body: (rowData: any) => getSalesOfficeLabel(rowData.bzoffiCd),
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
        header: '통합발행',
        field: 'detailCnt',
        body: (rowData: CollectionBillResponse) =>
          (rowData.detailCnt ?? 0) > 1 ? `통합(${rowData.detailCnt})` : '-',
        sortable: true,
      },
      {
        header: '전송',
        field: 'sendYn',
        body: (rowData: CollectionBillResponse) =>
          rowData.sendYn ? '전송' : '미전송',
        sortable: true,
      },
      {
        header: '선수금여부',
        field: 'advreceYn',
        body: (rowData: CollectionBillResponse) =>
          rowData.advreceYn ? 'Y' : 'N',
        sortable: true,
      },
      {
        header: '마감여부',
        field: 'closingCd',
        body: (rowData: CollectionBillResponse) =>
          rowData.closingCd === 'CLCD_Y' ? 'Y' : 'N',
        sortable: true,
      },
      {
        header: '입금일',
        field: 'colbillDt',
        sortable: true,
      },
      {
        header: '입금구분',
        field: 'payMethodCd',
        body: (data: CollectionBillResponse) =>
          getSystemCodeName('PMMT', data.payMethodCd),
        sortable: true,
      },
      {
        header: '카드/은행명',
        field: 'cardCompNm',
        body: (rowData: CollectionBillResponse) =>
          rowData.payMethodCd === 'PMMT_DP'
            ? rowData.cardCompNm || bankInfoMap[rowData.accountNo] || ''
            : (rowData.cardCompNm ?? ''),
        sortable: true,
      },
      {
        header: '카드번호/계좌번호',
        field: 'cardNo',
        body: (rowData: CollectionBillResponse) =>
          rowData.payMethodCd === 'PMMT_CD'
            ? (rowData.cardNo ?? '')
            : (rowData.accountNo ?? ''),
        sortable: true,
      },
      {
        header: '통화단위',
        field: 'crcyCd',
        sortable: true,
      },
      {
        header: '입금액',
        field: 'payAmt',
        body: rowData => (rowData.payAmt ?? 0).toLocaleString(),
        sortable: true,
      },
      {
        header: '회계번호',
        field: 'salesSlstmtNo',
        sortable: true,
      },
      {
        header: '비고',
        field: 'remark',
        sortable: true,
      },
      {
        header: 'SAP 고객코드',
        field: 'sapCustCd',
        sortable: true,
      },
      {
        header: '카드승인번호',
        field: 'cardApprNo',
        sortable: true,
      },
      {
        header: '카드거래구분',
        field: 'tradeNo',
        sortable: true,
      },
      {
        header: '카드주문번호',
        field: 'cardBillNo',
        sortable: true,
      },
      {
        header: '통장회계연도',
        field: 'accountYear',
        sortable: true,
      },
      {
        header: '통장가수금전표',
        field: 'surecpSlstmtNo',
        sortable: true,
      },
    ],
    [getSystemCodeName, getSalesOfficeLabel, bankInfoMap]
  )

  const btnsList: FormBtn[] = [
    {
      key: 'add',
      action: handleResetForm,
      authorities: ['AU_INM'],
      roles: ['RO_SLHP', 'RO_DPP'],
    },
    {
      key: 'save',
      action: formik.handleSubmit,
      authorities: ['AU_INM'],
      roles: ['RO_SLHP', 'RO_DPP'],
    },
  ]

  const handleLedgerExcelDownload = useCallback(
    async (startDt?: string, endDt?: string) => {
      if (!custCdSelect) return
      try {
        const response = await collectionService.getCollectionLedgerExcel(
          custCdSelect,
          startDt,
          endDt
        )
        const url = window.URL.createObjectURL(response.data)
        const a = document.createElement('a')
        a.href = url
        a.download = `거래내역_${dayjs().format('YYYYMMDDHHmm')}.xlsx`
        document.body.appendChild(a)
        a.click()
        a.remove()
        window.URL.revokeObjectURL(url)
      } catch (error) {
        console.error('[거래내역 엑셀 다운로드 실패]', error)
        openAlert('오류', '엑셀 다운로드에 실패했습니다.')
      }
    },
    [custCdSelect, openAlert]
  )

  const tableBtnList: FormBtn[] = [
    {
      key: 'del',
      action: handleDeleteColbill,
      disabled:
        checkboxSelection.length === 0 || // 선택된 항목이 없으면 비활성화
        checkboxSelection.some(item => item.sendYn), // 하나라도 이미 전송됐으면 비활성화
      authorities: ['AU_INM'],
      roles: ['RO_SLHP', 'RO_DPP'],
    },
    {
      key: 'add',
      txt: '전송',
      action: handleSendToErp,
      disabled:
        checkboxSelection.length === 0 || // 선택된 항목이 없으면 비활성화
        checkboxSelection.some(item => item.sendYn), // 하나라도 이미 전송됐으면 비활성화
      authorities: ['AU_INM'],
      roles: ['RO_SLHP', 'RO_DPP'],
    },
  ]

  return {
    // 검색
    searchForm,
    mergedSearchParam,
    handleSearch,
    handleResetSearch,
    // form 사용
    formik,
    closingOptions,
    // 자동완성 관련
    directAcctDisplay,
    custCdSelect,
    custNm,
    // 옵션
    salesOfficeOptions,
    payMethodCdOption,
    cardBankOptions,
    // 핸들러
    handleAcctAutoComp,
    handleOpenCardHistoryDlg,
    handleOpenBankHistoryDlg,
    handleSelectChange,
    handleCustCdAutoSelect,
    handleCardBankSelect,
    handleLedgerExcelDownload,
    // api 데이터
    ledger,
    transactions,
    selectedColBill,
    setSelectedColBill,
    checkboxSelection,
    setCheckBoxSelection,
    cardModalData,
    // 컬럼
    dtColumns,
    dtColumns2,
    //버튼
    btnsList,
    tableBtnList,
    // 드릴다운 분배 조회 모달
    detailModalVisible,
    setDetailModalVisible,
    detailModalData,
    detailModalLoading,
    detailModalMeta,
    handleOpenDetailModal,
    bankInfoMap,
    // 거래내역 날짜 필터
    ledgerStartDt,
    setLedgerStartDt,
    ledgerEndDt,
    setLedgerEndDt,
    isErpSending,
    erpSendProgress,
  }
}
