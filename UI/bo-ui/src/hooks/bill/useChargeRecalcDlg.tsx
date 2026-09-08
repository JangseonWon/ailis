import {
  ChargeMismatchResponse,
  ChargeMismatchSearchParam,
} from '@/core/dto/bill/chargeRecalc.dto'
import { customerBillService } from '@/core/services/bill/customerBill.service'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { ColumnProps } from 'primereact/column'
import { Toast } from 'primereact/toast'
import { RefObject, useCallback, useEffect, useMemo, useState } from 'react'

interface Props {
  isDialogShow: boolean
  closeDialog: (onReset?: () => void) => void
  actionTrigger: (actionName: string, params?: any) => void
  toast: RefObject<Toast | null>
}

export const useChargeRecalcDlg = ({
  isDialogShow,
  closeDialog,
  actionTrigger,
  toast,
}: Props) => {
  const [mismatchItems, setMismatchItems] = useState<ChargeMismatchResponse[]>(
    []
  )
  const [selectedRows, setSelectedRows] = useState<ChargeMismatchResponse[]>([])
  const [isLoading, setIsLoading] = useState(false)
  const [isUpdating, setIsUpdating] = useState(false)
  const [searchParams, setSearchParams] = useState<ChargeMismatchSearchParam>({
    startDt: '',
    endDt: '',
    custCd: '',
  })

  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const resetState = useCallback(() => {
    setMismatchItems([])
    setSelectedRows([])
    setIsLoading(false)
    setIsUpdating(false)
  }, [])

  // 다이얼로그 닫힐 때 초기화
  useEffect(() => {
    if (!isDialogShow) {
      resetState()
    }
  }, [isDialogShow, resetState])

  const handleSearchParamChange = useCallback((name: string, value: any) => {
    setSearchParams(prev => ({ ...prev, [name]: value }))
  }, [])

  const handleSearch = useCallback(async () => {
    if (!searchParams.startDt || !searchParams.endDt) {
      openAlert('알림', '조회 기간을 입력해주세요.')
      return
    }

    setIsLoading(true)
    setSelectedRows([])
    try {
      const params: ChargeMismatchSearchParam = {
        startDt: searchParams.startDt,
        endDt: searchParams.endDt,
      }
      if (searchParams.custCd) {
        params.custCd = searchParams.custCd
      }
      const response = await customerBillService.getChargeMismatchItems(params)
      setMismatchItems(response.data || [])
    } catch {
      openAlert('오류', '수가 불일치 목록 조회에 실패했습니다.')
      setMismatchItems([])
    } finally {
      setIsLoading(false)
    }
  }, [searchParams, openAlert])

  const handleUpdate = useCallback(async () => {
    if (selectedRows.length === 0) {
      openAlert('알림', '갱신할 항목을 선택해주세요.')
      return
    }

    const doUpdate = async () => {
      setIsUpdating(true)
      try {
        const command = {
          items: selectedRows.map(row => ({
            tstItemId: row.tstItemId,
            demandCharge: row.newDemandCharge,
            supval: row.newSupval,
            addtax: row.newAddtax,
          })),
        }
        const response = await customerBillService.recalcDemandCharges(command)
        const updatedCount = response.data

        toast.current?.show({
          severity: 'success',
          summary: '완료',
          detail: `${updatedCount}건의 수가가 갱신되었습니다.${'\n\n※ 청구서가 이미 생성된 경우 재생성이 필요합니다.'}`,
          life: 5000,
        })

        // 목록 재조회
        await handleSearch()
        // 부모 데이터 새로고침
        actionTrigger('refresh')
      } catch {
        openAlert('오류', '수가 갱신에 실패했습니다.')
      } finally {
        setIsUpdating(false)
      }
    }

    openConfirm(
      '확인',
      `선택한 ${selectedRows.length}건의 수가를 갱신하시겠습니까?`,
      doUpdate
    )
  }, [selectedRows, handleSearch, actionTrigger, openAlert, openConfirm, toast])

  const formatCurrency = (value: number | null | undefined) => {
    if (value === null || value === undefined) return ''
    return value.toLocaleString('ko-KR')
  }

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        selectionMode: 'multiple' as const,
        style: { width: '36px' },
      },
      {
        header: '의뢰일',
        field: 'tstReqDt',
        style: { width: '110px' },
      },
      {
        header: '의뢰번호',
        field: 'tstReqNo',
        style: { width: '100px' },
      },
      {
        header: '거래처코드',
        field: 'custCd',
        style: { width: '110px' },
      },
      {
        header: '검사코드',
        field: 'tstCd',
        style: { width: '100px' },
      },
      {
        header: '검사명',
        field: 'tstNm',
        style: { minWidth: '150px' },
      },
      {
        header: '현재금액',
        field: 'currentDemandCharge',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
        body: (row: ChargeMismatchResponse) =>
          formatCurrency(row.currentDemandCharge),
      },
      {
        header: '변경금액',
        field: 'newDemandCharge',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
        body: (row: ChargeMismatchResponse) => (
          <span className='font-semibold text-blue-600'>
            {formatCurrency(row.newDemandCharge)}
          </span>
        ),
      },
      {
        header: '차액',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'right' },
        body: (row: ChargeMismatchResponse) => {
          const diff = row.newDemandCharge - row.currentDemandCharge
          const color = diff > 0 ? 'text-red-500' : 'text-blue-500'
          return (
            <span className={`font-semibold ${color}`}>
              {diff > 0 ? '+' : ''}
              {formatCurrency(diff)}
            </span>
          )
        },
      },
    ],
    []
  )

  // 합계 계산
  const totals = useMemo(
    () => ({
      currentTotal: mismatchItems.reduce(
        (s, r) => s + (r.currentDemandCharge ?? 0),
        0
      ),
      newTotal: mismatchItems.reduce((s, r) => s + (r.newDemandCharge ?? 0), 0),
      diffTotal: mismatchItems.reduce(
        (s, r) => s + (r.newDemandCharge - r.currentDemandCharge),
        0
      ),
      count: mismatchItems.length,
    }),
    [mismatchItems]
  )

  const tempDtData = useMemo(
    () => ({
      getData() {
        return mismatchItems
      },
      getDtData() {
        return Promise.resolve(mismatchItems)
      },
    }),
    [mismatchItems]
  )

  return {
    mismatchItems,
    selectedRows,
    setSelectedRows,
    isLoading,
    isUpdating,
    searchParams,
    handleSearchParamChange,
    handleSearch,
    handleUpdate,
    resetState,
    dtColumns,
    totals,
    tempDtData,
  }
}
