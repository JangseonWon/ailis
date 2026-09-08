import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

export const useCardHistoryDlg = (initialSelected?: any) => {
  // ===== 변수 선언 =====
  // 현재 선택된 입금내역 관리
  const [selectedTrans, setSelectedTrans] = useState<any | null>(
    initialSelected ?? null
  )
  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])
  const { dialogData, closeDialog, actionTrigger } = useDialog(
    DialogType.CardHistoryDlg
  )
  const isEdit = dialogData?.isEdit ?? false

  // 등록 구분 Options
  const regYnOption = [
    { label: 'Y', value: 'true' },
    { label: 'N', value: 'false' },
  ]

  // ===== 검색 폼 관리 (useSearchForm 사용) =====
  const searchForm = useSearchForm(
    {
      startDt: dayjs().format('YYYY-MM-DD'),
      endDt: dayjs().format('YYYY-MM-DD'),
      payDivCd: '',
      regYn: 'false',
    },
    () => {}
  )

  const mergedSearchParam = useMemo(() => {
    return {
      ...searchForm.searchParam,
      startDt: dayjs(searchForm.searchParam.startDt).format('YYYYMMDD'),
      endDt: dayjs(searchForm.searchParam.endDt).format('YYYYMMDD'),
    }
  }, [searchForm.searchParam])

  useEffect(() => {
    if (isEdit) {
      searchForm.setFieldValue('startDt', dialogData?.selectedData.colbillDt)
      searchForm.setFieldValue('endDt', dialogData?.selectedData.colbillDt)
      searchForm.submitForm()
    }

    setSelectedTrans(initialSelected ?? null)
  }, [initialSelected, isEdit])

  // ===== Formik 필드 onChange 핸들러 =====
  // 검색 버튼 핸들러
  const handleSearch = async () => {
    searchForm.submitForm()

    setSelectedTrans(null)
  }

  // 검색 초기화 핸들러
  const handleReset = useCallback(() => {
    searchForm.handleReset()
    setSelectedTrans(null)
  }, [searchForm])

  // 입금 내역 클릭 핸들러
  const handleSelectionChange = useCallback((e: any) => {
    setSelectedTrans(e.value)
  }, [])

  const handleRegi = useCallback(() => {
    actionTrigger('onCloseWithSelected', selectedTrans)
    closeDialog()
  }, [selectedTrans])

  // ===== Formik 설정 =====
  // 신용카드 입금내역 조회 columns
  const transColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '등록여부',
        field: 'regYn',
        style: { width: '60px' },
        body: rowData => (rowData.regYn == true ? 'Y' : 'N'),
      },
      {
        header: '거래구분',
        field: 'payDivCd',
        style: { width: '80px' },
        body: rowData => (rowData.payDivCd == '10' ? '승인' : '취소'),
      },
      {
        header: '상점ID',
        field: 'shopId',
        style: { width: '150px' },
      },
      {
        header: '거래번호',
        field: 'tradeNo',
      },
      {
        header: '주문번호',
        field: 'cardBillNo',
      },
      {
        header: '결제기관코드',
        field: 'cardCompCd',
        style: { width: '100px' },
      },
      {
        header: '결제기관코드명',
        field: 'cardCompNm',
        style: { width: '130px' },
      },
      {
        header: '카드번호',
        field: 'cardNo',
      },
      {
        header: '할부개월',
        field: 'instlMonth',
        style: { width: '60px' },
        body: rowData => rowData.instlMonth + '개월',
      },
      {
        header: '거래금액',
        field: 'payAmt',
        style: { width: '130px' },
        bodyStyle: { textAlign: 'right' },
        body: rowData => rowData.payAmt.toLocaleString(),
      },
      {
        header: '미정산금액',
        field: 'outamt',
        style: { width: '130px' },
        bodyStyle: { textAlign: 'right' },
        body: rowData => rowData.outamt.toLocaleString(),
      },
      {
        header: '결제일자',
        field: 'payDt',
        style: { width: '130px' },
        body: rowData => dayjs(rowData.payDt).format('YYYY-MM-DD'),
      },
      {
        header: '결제시간',
        field: 'payTime',
        style: { width: '100px' },
        body: rowData => {
          const time = rowData.payTime
          if (!time || time.length !== 6) return time

          return `${time.slice(0, 2)}:${time.slice(2, 4)}:${time.slice(4, 6)}`
        },
      },
      {
        header: '승인번호',
        field: 'cardApprNo',
        style: { width: '130px' },
      },
    ],
    []
  )

  // ===== 수금(colbill) 목록 columns =====
  const colbillColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '고객코드',
        field: 'custCd',
        style: { width: '100px' },
      },
      {
        header: '고객명',
        field: 'custNm',
        style: { width: '200px', textAlign: 'left' },
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '입금일',
        field: 'colbillDt',
        style: { width: '120px' },
      },
      {
        header: '입금액',
        field: 'payAmt',
        style: { width: '130px' },
        bodyStyle: { textAlign: 'right' },
        body: (rowData: any) => rowData.payAmt?.toLocaleString(),
      },
      {
        header: '입금구분',
        field: 'payMethodNm',
        style: { width: '90px' },
      },
      {
        header: '마감여부',
        field: 'closingCd',
        style: { width: '80px' },
        body: (rowData: any) =>
          rowData.closingCd === 'CLCD_Y' ? 'Y' : 'N',
      },
      {
        header: '선수금',
        field: 'advreceYn',
        style: { width: '70px' },
        body: (rowData: any) => (rowData.advreceYn ? 'Y' : 'N'),
      },
      {
        header: '비고',
        field: 'remark',
        bodyStyle: { textAlign: 'left' },
      },
    ],
    []
  )

  return {
    transColumns,
    colbillColumns,
    emptyMessage,
    searchForm,
    handleSearch,
    handleReset,
    selectedTrans,
    handleSelectionChange,
    regYnOption,
    mergedSearchParam,
    handleRegi,
  }
}
