import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

export const useBankHistoryDlg = (initialSelected?: any) => {
  // ===== 변수 선언 =====
  // 현재 선택된 입금내역 관리
  const [selectedTrans, setSelectedTrans] = useState<any | null>(
    initialSelected ?? null
  )
  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])
  const { dialogData, closeDialog, actionTrigger } = useDialog(
    DialogType.BankHistoryDlg
  )
  const isEdit = dialogData?.isEdit ?? false

  // 등록 구분 Options
  const regYnOption = [
    { label: 'Y', value: 'true' },
    { label: 'N', value: 'false' },
  ]

  // ===== 검색 폼 관리 (useSearchForm 사용) =====
  const parentStartDt =
    dialogData?.parentStartDt ?? dayjs().format('YYYY-MM-DD')
  const parentEndDt = dialogData?.parentEndDt ?? dayjs().format('YYYY-MM-DD')

  const searchForm = useSearchForm(
    {
      startDt: parentStartDt,
      endDt: parentEndDt,
      regYn: 'false',
    },
    () => {}
  )

  useEffect(() => {
    setSelectedTrans(initialSelected ?? null)
  }, [initialSelected])

  useEffect(() => {
    if (isEdit) {
      searchForm.setFieldValue('startDt', dialogData?.selectedData.colbillDt)
      searchForm.setFieldValue('endDt', dialogData?.selectedData.colbillDt)
      searchForm.submitForm()
    } else {
      searchForm.setFieldValue('startDt', parentStartDt)
      searchForm.setFieldValue('endDt', parentEndDt)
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
  // 은행계좌 입금내역 조회 columns
  const transColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '등록여부',
        field: 'regYn',
        style: { width: '60px' },
        body: rowData => (rowData.regYn == true ? 'Y' : 'N'),
      },
      {
        header: '계좌',
        field: 'accountNo',
        style: { width: '150px' },
      },
      {
        header: '회계연도',
        field: 'accountYear',
        style: { width: '80px' },
      },
      {
        header: '가수금 전표번호',
        field: 'surecpSlstmtNo',
        style: { width: '150px' },
      },
      {
        header: '입금일자',
        field: 'depositDt',
        style: { width: '130px' },
      },
      {
        header: '입금액',
        field: 'depositAmt',
        style: { width: '130px' },
        bodyStyle: { textAlign: 'right' },
        body: rowData => rowData.depositAmt.toLocaleString(),
      },
      {
        header: '미정산금액',
        field: 'outamt',
        style: { width: '130px' },
        bodyStyle: { textAlign: 'right' },
        body: rowData => rowData.outamt.toLocaleString(),
      },
      {
        header: '통화',
        field: 'crcyNm',
        style: { width: '80px' },
      },
      {
        header: '적요',
        field: 'remark',
        bodyStyle: { textAlign: 'left' },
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
        body: (rowData: any) => (rowData.closingCd === 'CLCD_Y' ? 'Y' : 'N'),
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
    handleRegi,
  }
}
