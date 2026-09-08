import {
  DemandResponse,
  RequestResponse,
} from '@/core/dto/bill/customerBill.dto'
import { customerBillService } from '@/core/services/bill/customerBill.service'
import chargeService from '@/core/services/customer/charge.service'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { usePageDraft } from '@hooks/shared/usePageDraft'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useRef, useState } from 'react'

export const useRequestDetails = () => {
  const isDraftReadyRef = useRef(false)
  const { getDraft, saveDraft } = usePageDraft<{
    values: {
      clcdYn: string
      startDt: string
      endDt: string
      custCd: string
      branchCd: string
    }
    searchParam: {
      clcdYn: string
      startDt: string
      endDt: string
      custCd: string
      branchCd: string
    }
    directAcctDisplay: string
  }>({ version: 1 })

  // ===== 변수 선언 =====
  const { useCodeOptions } = useSystemCode(['CLCD'])
  const [selectedBill, setSelectedBill] = useState<DemandResponse>() // 현재 선택된 청구리스트 관리(출력용)
  const [searchBill, setSearchBill] = useState<DemandResponse | null>() // 현재 선택된 청구리스트 관리(의뢰내역 조회용)
  const [requestData, setRequestData] = useState<RequestResponse[] | []>([]) // requestList 데이터
  const clCdOptions = useCodeOptions('CLCD') // 청구구분 options
  const [salesOfficeOptions, setSalesOfficeOptions] = useState<any[]>([]) // 영업소 options
  const [directAcctDisplay, setDirectAcctDisplay] = useState('') // 직접거래처 자동완성 display 상태 관리
  const emptyMessage = useMemo(() => customEmptyMessageThin(), [])
  const [refreshKey, setRefreshKey] = useState(0)
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const lastMonth = dayjs().subtract(1, 'month')

  // ===== 검색 폼 관리 (useSearchForm 사용) =====
  const searchForm = useSearchForm(
    {
      clcdYn: 'CLCD_Y',
      startDt: lastMonth.startOf('month').format('YYYY-MM-DD'),
      endDt: lastMonth.endOf('month').format('YYYY-MM-DD'),
      custCd: '',
      branchCd: '',
    },
    () => {
      setRefreshKey(prev => prev + 1)
    }
  )

  const requestSearch = useSearchForm(
    {
      custCd: '',
      startDt: lastMonth.startOf('month').format('YYYY-MM-DD'),
      endDt: lastMonth.endOf('month').format('YYYY-MM-DD'),
      demandId: '',
      closingCd: '',
    },
    () => {}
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

  // 검색 파라미터 병합
  const mergedSearchParam = useMemo(() => {
    const params: any = {
      _refreshKey: refreshKey,
    }

    // 빈 값이 아닌 경우만 추가
    if (searchForm.searchParam.clcdYn) {
      params.clcdYn = searchForm.searchParam.clcdYn
    }
    if (searchForm.searchParam.startDt) {
      params.startDt = searchForm.searchParam.startDt
    }
    if (searchForm.searchParam.endDt) {
      params.endDt = searchForm.searchParam.endDt
    }
    if (searchForm.searchParam.custCd) {
      params.custCd = searchForm.searchParam.custCd
    }
    if (searchForm.searchParam.branchCd) {
      params.branchCd = searchForm.searchParam.branchCd
    }

    return params
  }, [searchForm.searchParam, refreshKey])

  // ===== API 호출 =====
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

  const { callApi: getRequestList } = useApi({
    api: customerBillService.getRequestListAll,
    onSuccess: data => {
      setRequestData(data)
    },
    onError: () => {
      openAlert('오류', '의뢰내역 조회중 오류가 발생했습니다.')
    },
  })

  // ===== Formik 필드 onChange 핸들러 =====
  // 검색 버튼 핸들러
  const handleSearch = () => {
    setDirectAcctDisplay('')
    setSearchBill(null)
    setRequestData([])
    return searchForm.submitForm()
  }

  // 검색 초기화 핸들러
  const handleReset = useCallback(() => {
    setDirectAcctDisplay('')
    setSearchBill(null)
    setRequestData([])
    searchForm.handleReset()
  }, [searchForm])

  // 직접거래처 자동 완성 핸들러
  const handleAcctAutoComp = useCallback(
    (e: { value: string; selectedItem?: any }) => {
      if (e.selectedItem) {
        setDirectAcctDisplay(
          `${e.selectedItem.directAcctCd} - ${e.selectedItem.directAcctNm}`
        )
        searchForm.setFieldValue('custCd', e.selectedItem.directAcctCd)
      } else {
        setDirectAcctDisplay(e.value)
        searchForm.setFieldValue('custCd', e.value)
      }
    },
    [searchForm]
  )

  // 청구 리스트 상세 조회 핸들러
  const handleSelectionChange = useCallback(
    async (e: DemandResponse) => {
      if (!e) {
        setRequestData([])
        return
      }

      setSearchBill(e)

      await getRequestList({
        custCd: e?.custCd ?? '',
        startDt: searchForm.searchParam.startDt,
        endDt: searchForm.searchParam.endDt,
        demandId: e?.demandId,
        closingCd: searchForm.searchParam.clcdYn,
      })
    },
    [searchForm]
  )

  // 출력 버튼 핸들러
  const handlePrint = useCallback(() => {}, [])

  // ===== Formik 설정 =====
  // topBtns 설정(출력 버튼)
  const topBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', txt: '출력', action: handlePrint, authorities: ['AU_INS'] },
    ],
    []
  )

  // 청구 리스트 columns
  const billColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '청구',
        field: '',
        body: 'Y',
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
        header: '영업소',
        field: 'bzoffiCd',
        body: rowData => {
          const foundOption = salesOfficeOptions.find(
            option => option.value === rowData.bzoffiCd
          )
          return foundOption ? foundOption.label : ''
        },
        sortable: true,
      },
      {
        header: '청구기준일',
        field: 'demandDt',
        sortable: true,
      },
      {
        header: '기준수가',
        field: 'stndPrice',
        style: { textAlign: 'right' },
        body: (rowData: any) => rowData.stndPrice.toLocaleString(),
        sortable: true,
      },
      {
        header: '공급가액',
        field: 'supval',
        style: { textAlign: 'right' },
        body: (rowData: any) => rowData.supval.toLocaleString(),
        sortable: true,
      },
      {
        header: '부가세액',
        field: 'addtax',
        style: { textAlign: 'right' },
        body: (rowData: any) => rowData.addtax.toLocaleString(),
        sortable: true,
      },
      {
        header: '청구수가',
        field: 'demandCharge',
        style: { textAlign: 'right' },
        body: (rowData: any) => rowData.demandCharge.toLocaleString(),
        sortable: true,
      },
      {
        header: '할인금액',
        field: '',
        style: { textAlign: 'right' },
        body: (rowData: any) =>
          (rowData.stndPrice - rowData.demandCharge).toLocaleString() || '0',
        sortable: true,
      },
      {
        header: '할인율',
        field: 'dscntRate',
        style: { textAlign: 'right' },
        body: rowData =>
          rowData.dscntRate ? Number(rowData.dscntRate).toFixed(1) + '%' : '0%',
        sortable: true,
      },
      {
        header: '생성자',
        field: 'creator',
        sortable: true,
      },
      {
        header: '생성일시',
        field: 'createDtime',
        body: rowData =>
          rowData.createDtime?.replace('T', ' ').split('.')[0] ?? '',
        sortable: true,
      },
      {
        header: '출력일시',
        field: 'invcOutputDtime',
        sortable: true,
      },
      {
        header: '전표번호',
        field: 'slstmtNo',
        sortable: true,
      },
      {
        header: '회계코드',
        field: 'sapCustCd',
        sortable: true,
      },
      {
        header: '계산서발행',
        field: 'billPublYn',
        body: rowData => (rowData.billPublYn == true ? 'Y' : 'N'),
        sortable: true,
      },
      {
        header: '고객이메일',
        field: 'invcRecpEmailAddr',
        sortable: true,
      },
      {
        header: '메모',
        field: 'demandMemo',
        sortable: true,
      },
    ],
    [salesOfficeOptions]
  )

  // 의뢰 내역 columns
  const requestColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '의뢰일자',
        field: 'tstReqDt',
        sortable: true,
      },
      {
        header: '의뢰번호',
        field: 'tstReqNo',
        sortable: true,
      },
      {
        header: '수진자명',
        field: 'patNm',
        style: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '재수탁고객코드',
        field: 'custCd',
        sortable: true,
      },
      {
        header: '재수탁고객명',
        field: 'custNm',
        style: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '차트번호',
        field: 'hospChartNo',
        sortable: true,
      },
      {
        header: '검사코드',
        field: 'tstCd',
        sortable: true,
      },
      {
        header: '검사항목명',
        field: 'tstNm',
        style: { textAlign: 'left' },
        sortable: true,
      },
      {
        header: '기준수가',
        field: 'stndPrice',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: any) => (rowData.stndPrice ?? 0).toLocaleString(),
        sortable: true,
      },
      {
        header: '공급가액',
        field: '',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: any) =>
          (
            (rowData.closingSpecialCharge ?? 0) - (rowData.closingAddtax ?? 0)
          ).toLocaleString(),
        sortable: true,
      },
      {
        header: '부가세액',
        field: 'closingAddTax',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: any) => (rowData.closingAddtax ?? 0).toLocaleString(),
        sortable: true,
      },
      {
        header: '청구수가',
        field: 'closingSpecialCharge',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: any) =>
          (rowData.closingSpecialCharge ?? 0).toLocaleString(),
        sortable: true,
      },
      {
        header: '등록자ID',
        field: 'creator',
        sortable: true,
      },
      {
        header: '등록일시',
        field: 'createDtime',
        body: rowData => rowData.createDtime.replace('T', ' ').split('.')[0],
        sortable: true,
      },
      {
        header: '메모',
        field: 'closingMemo',
        sortable: true,
      },
    ],
    []
  )

  const [billListTotals, setBillListTotals] = useState({
    stndPrice: 0,
    supval: 0,
    addtax: 0,
    demandCharge: 0,
    discountAmt: 0,
  })

  const handleBillValueChange = useCallback((rows: DemandResponse[]) => {
    const totals = (rows ?? []).reduce(
      (acc, row) => {
        const stndPrice = row.stndPrice ?? 0
        const demandCharge = row.demandCharge ?? 0
        return {
          stndPrice: acc.stndPrice + stndPrice,
          supval: acc.supval + (row.supval ?? 0),
          addtax: acc.addtax + (row.addtax ?? 0),
          demandCharge: acc.demandCharge + demandCharge,
          discountAmt: acc.discountAmt + (stndPrice - demandCharge),
        }
      },
      { stndPrice: 0, supval: 0, addtax: 0, demandCharge: 0, discountAmt: 0 }
    )
    setBillListTotals(totals)
  }, [])

  const requestTotals = useMemo(
    () =>
      (requestData as RequestResponse[]).reduce(
        (acc, row) => {
          const stndPrice = parseFloat(row.stndPrice) || 0
          const closingSpecialCharge =
            parseFloat(row.closingSpecialCharge ?? '0') || 0
          const closingAddtax = parseFloat(row.closingAddtax ?? '0') || 0
          const supval = closingSpecialCharge - closingAddtax
          return {
            stndPrice: acc.stndPrice + stndPrice,
            supval: acc.supval + supval,
            closingAddtax: acc.closingAddtax + closingAddtax,
            closingSpecialCharge:
              acc.closingSpecialCharge + closingSpecialCharge,
          }
        },
        { stndPrice: 0, supval: 0, closingAddtax: 0, closingSpecialCharge: 0 }
      ),
    [requestData]
  )

  return {
    billColumns,
    requestColumns,
    emptyMessage,
    searchForm,
    topBtns,
    selectedBill,
    handleSelectionChange,
    salesOfficeOptions,
    handleSearch,
    handleReset,
    handleAcctAutoComp,
    directAcctDisplay,
    clCdOptions,
    requestSearch,
    requestData,
    requestTotals,
    billListTotals,
    handleBillValueChange,
    searchBill,
    handlePrint,
    mergedSearchParam,
  }
}
