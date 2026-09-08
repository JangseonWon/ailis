import {
  ChargeCommand,
  ChargeResponse,
  ChargeSearchParam,
  ChargeUpdateCommand,
} from '@/core/dto/customer/charge.dto'
import { StandardChargeResponse } from '@/core/dto/tst/testItem.dto'
import { ApprovalStatus } from '@/core/enums/customer/charge.enums'
import { DialogType } from '@/core/enums/shared/common.enums'
import chargeService from '@/core/services/customer/charge.service'
import customerService from '@/core/services/customer/customer.service'
import useDialog from '@/hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { DialogKind } from '@store/useGlobalStore'
import dayjs from 'dayjs'
import { ColumnProps } from 'primereact/column'
import { useCallback, useEffect, useMemo, useState } from 'react'

type PeriodType = 'PAST' | 'CURRENT' | 'FUTURE'

type CustOption = {
  label: string
  value: string
  custCd: string
  custNm: string
  crcyCd: string
  addtaxInclYn: boolean
}

type TstCdSelectOption = {
  label: string
  value: string
  tstNm: string
}

const classifyPeriod = (
  applyStartDt: string | undefined,
  applyEndDt: string | undefined,
  today: string
): PeriodType => {
  if (!applyStartDt || !applyEndDt) return 'CURRENT' // 기본값

  const startDt = dayjs(applyStartDt)
  const endDt = dayjs(applyEndDt)
  const todayDt = dayjs(today)

  if (endDt.isBefore(todayDt, 'day')) return 'PAST'
  if (startDt.isAfter(todayDt, 'day')) return 'FUTURE'
  return 'CURRENT'
}

const initialCharge: Partial<ChargeResponse> = {
  custMstId: '',
  custNm: '',
  custCd: '',
  applyStartDt: dayjs().format('YYYY-MM-DD'),
  applyEndDt: '9999-12-31',
  tstCd: '',
  crcyCd: 'CRCY_KRW',
  specialCharge: 0,
  supval: undefined,
  addtax: undefined,
  remark: '',
  stndPrice: undefined,
}

interface Props {
  isDialogShow: boolean
  custChargeId?: string
  dialogKind: DialogKind
  onSuccess: () => void
}

export const useChargeDetailDlg = ({
  isDialogShow,
  custChargeId,
  dialogKind,
  onSuccess,
}: Props) => {
  const [charge, setCharge] = useState<Partial<ChargeResponse>>(initialCharge)
  const [custOptions, setCustOptions] = useState<CustOption[]>([])
  const [tstCdOptions, setTstCdOptions] = useState<TstCdSelectOption[]>([])
  const [isLoadingCust, setIsLoadingCust] = useState(false)
  const [isLoadingTstCd, setIsLoadingTstCd] = useState(false)
  const [historyParams, setHistoryParams] = useState<ChargeSearchParam | null>(
    null
  )
  const [standardChargeParams, setStandardChargeParams] = useState<
    string | null
  >(null)
  const [isSaving, setIsSaving] = useState(false)
  const [isDeleting, setIsDeleting] = useState(false)
  const [selectedHistory, setSelectedHistory] = useState<ChargeResponse | null>(
    null
  )
  const [periodType, setPeriodType] = useState<PeriodType>('CURRENT')
  const [targetCustChargeId, setTargetCustChargeId] = useState<string | null>(
    null
  )
  const [originalStartDt, setOriginalStartDt] = useState<string | null>(null)

  const { useCodeOptions } = useSystemCode(['CRCY'])
  const currencyOptions = useCodeOptions('CRCY')
  const { openAlert, openConfirm } = useDialog(DialogType.CustomDlg)

  const fetchCustOptions = useCallback(async () => {
    setIsLoadingCust(true)
    try {
      const response = await customerService.getCustSimpleList()
      const options: CustOption[] = (response.data || [])
        .filter(item => item.custMstId)
        .map(item => ({
          label: `${item.custCd} - ${item.custNm}`,
          value: item.custMstId!,
          custCd: item.custCd || '',
          custNm: item.custNm || '',
          crcyCd: item.crcyCd || 'CRCY_KRW',
          addtaxInclYn: item.addtaxInclYn ?? true,
        }))
      setCustOptions(options)
    } catch {
      setCustOptions([])
    } finally {
      setIsLoadingCust(false)
    }
  }, [])

  const fetchTstCdOptions = useCallback(async () => {
    setIsLoadingTstCd(true)
    try {
      const response = await chargeService.getTstCdSimpleList({ useYn: true })
      const options: TstCdSelectOption[] = (response.data || []).map(item => ({
        label: `${item.tstCd} - ${item.tstNm}`,
        value: item.tstCd,
        tstNm: item.tstNm,
      }))
      setTstCdOptions(options)
    } catch {
      setTstCdOptions([])
    } finally {
      setIsLoadingTstCd(false)
    }
  }, [])

  const setFieldValue = useCallback(
    (name: keyof ChargeResponse, value: any) => {
      setCharge(prev => ({ ...prev, [name]: value }))
    },
    []
  )

  useEffect(() => {
    if (!isDialogShow) return
    if (custOptions.length === 0) void fetchCustOptions()
    if (tstCdOptions.length === 0) void fetchTstCdOptions()
  }, [isDialogShow])

  useEffect(() => {
    // 다이얼로그가 닫혀있으면 아무것도 하지 않음
    if (!isDialogShow) {
      return
    }

    // 수정 모드: 옵션이 로딩 완료될 때까지 대기 (FormSelect 값 매칭을 위해)
    if (dialogKind === 'modify' && tstCdOptions.length === 0) return

    let isMounted = true

    const fetchChargeData = async (id: string) => {
      try {
        const response = await chargeService.getCharge(id)
        if (!isMounted) return

        const data = response.data

        const today = dayjs().format('YYYY-MM-DD')
        const type = classifyPeriod(data.applyStartDt, data.applyEndDt, today)

        setCharge(data)
        setPeriodType(type)
        setTargetCustChargeId(id)
        setOriginalStartDt(data.applyStartDt)
      } catch (error) {
        if (!isMounted) return
        openAlert('오류', '수가 정보를 불러오는데 실패했습니다.')
      }
    }

    if (dialogKind === 'modify' && custChargeId) {
      // 수정 모드: API에서 데이터 로드
      fetchChargeData(custChargeId)
    } else {
      // 신규 등록: 초기 상태로 설정
      setCharge({ ...initialCharge })
      setPeriodType('CURRENT')
      setTargetCustChargeId(null)
      setOriginalStartDt(null)
    }

    return () => {
      isMounted = false
    }
  }, [isDialogShow, custChargeId, dialogKind, tstCdOptions.length])

  useEffect(() => {
    if (charge.custMstId && charge.tstCd) {
      setHistoryParams({
        custMstId: charge.custMstId,
        tstCd: charge.tstCd,
        includeHistory: true,
      })
    } else {
      setHistoryParams(null)
    }
  }, [charge.custMstId, charge.tstCd])

  useEffect(() => {
    if (charge.tstCd) {
      setStandardChargeParams(charge.tstCd)
    } else {
      setStandardChargeParams(null)
    }
  }, [charge.tstCd])

  const handleChange = useCallback(
    (
      e:
        | React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>
        | { target: { name: string; value: any } }
    ) => {
      const { name, value } = e.target
      if (name === 'specialCharge' || name === 'supval' || name === 'addtax') {
        // 숫자 타입 필드 처리
        const numericValue = value === '' ? null : Number(value)
        setFieldValue(name as keyof ChargeResponse, numericValue)

        // 특별수가 입력 시 공급가액과 부가세 자동 계산
        if (name === 'specialCharge' && numericValue !== null) {
          const specialCharge = numericValue
          const selectedCust = custOptions.find(
            o => o.value === charge.custMstId
          )
          const inclYn = selectedCust?.addtaxInclYn ?? true

          const supval = inclYn
            ? Math.floor((specialCharge * 10) / 11) // 부가세 포함: 특별수가 * 10/11 버림
            : specialCharge // 부가세 미포함: 100% 공급가액
          const addtax = specialCharge - supval

          setCharge(prev => ({
            ...prev,
            specialCharge,
            supval,
            addtax,
          }))
        }
      } else {
        // 그 외 필드는 그대로 설정
        setFieldValue(name as keyof ChargeResponse, value)
      }
    },
    [setFieldValue, custOptions, charge.custMstId]
  )

  const handleCustSelectChange = useCallback(
    (e: { value: string }) => {
      const selected = custOptions.find(o => o.value === e.value)
      if (selected) {
        setCharge(prev => ({
          ...prev,
          custMstId: selected.value,
          custCd: selected.custCd,
          custNm: selected.custNm,
          crcyCd: selected.crcyCd || 'CRCY_KRW',
          specialCharge: 0,
          supval: undefined,
          addtax: undefined,
        }))
      } else {
        setCharge(prev => ({
          ...prev,
          custMstId: '',
          custCd: '',
          custNm: '',
          crcyCd: 'CRCY_KRW',
          specialCharge: 0,
          supval: undefined,
          addtax: undefined,
        }))
      }
    },
    [custOptions, setFieldValue]
  )

  const handleTstCdSelectChange = useCallback(
    (e: { value: string }) => {
      const selected = tstCdOptions.find(o => o.value === e.value)
      if (selected) {
        setFieldValue('tstCd', e.value)
        setFieldValue('tstNm', selected.tstNm)
      } else {
        setFieldValue('tstCd', '')
        setFieldValue('tstNm', '')
      }
    },
    [tstCdOptions, setFieldValue]
  )

  const handleSave = async () => {
    if (isSaving) return // 중복 클릭 방지

    try {
      setIsSaving(true)

      // 클라이언트 측 기본 validation
      if (!charge.custCd || !charge.tstCd) {
        openAlert('입력 오류', '고객과 검사코드는 필수 항목입니다.')
        return
      }

      if (!charge.applyStartDt) {
        openAlert('입력 오류', '적용시작일은 필수 항목입니다.')
        return
      }

      if (!charge.applyEndDt) {
        openAlert('입력 오류', '적용종료일은 필수 항목입니다.')
        return
      }

      // 날짜 역전 검증
      const startDt = dayjs(charge.applyStartDt)
      const endDt = dayjs(charge.applyEndDt)
      if (startDt.isAfter(endDt)) {
        openAlert('입력 오류', '적용시작일은 적용종료일보다 이전이어야 합니다.')
        return
      }

      if (charge.specialCharge === undefined || charge.specialCharge === null) {
        openAlert('입력 오류', '특별수가는 필수 항목입니다.')
        return
      }

      // 특별수가 = 공급가액 + 부가세 검증
      const currentSpecialCharge = charge.specialCharge ?? 0
      const currentSupval = charge.supval ?? 0
      const currentAddtax = charge.addtax ?? 0

      if (currentSpecialCharge !== currentSupval + currentAddtax) {
        openAlert(
          '입력 오류',
          '특별수가는 공급가액과 부가세의 합과 일치해야 합니다.'
        )
        return // Stop saving if validation fails
      }

      let successMsg = ''

      if (dialogKind === 'modify') {
        // 수정 모드: periodType 기반 분기
        if (!targetCustChargeId) {
          openAlert('오류', '수정할 수가 정보를 찾을 수 없습니다.')
          return
        }

        if (periodType === 'PAST') {
          openAlert('수정 불가', '과거 구간은 수정할 수 없습니다.')
          return
        }

        if (periodType === 'FUTURE') {
          // FUTURE: 시작일 제외, 종료일/금액만 수정
          const command: ChargeUpdateCommand = {
            applyStartDt: originalStartDt!, // 원본 시작일 그대로 전달
            applyEndDt: dayjs(charge.applyEndDt).format('YYYY-MM-DD'),
            crcyCd: charge.crcyCd!,
            specialCharge: charge.specialCharge!,
            supval: charge.supval ?? null,
            addtax: charge.addtax ?? null,
            remark: charge.remark ?? null,
          }
          await chargeService.updateCharge(targetCustChargeId, command)
          successMsg = '고객 수가가 수정되었습니다.'
        } else if (periodType === 'CURRENT') {
          // CURRENT: 이력 끊기 (사용자 입력 시작일 = 새 적용 시작일)
          const command: ChargeUpdateCommand = {
            applyStartDt: dayjs(charge.applyStartDt).format('YYYY-MM-DD'), // 새 적용 시작일
            applyEndDt: dayjs(charge.applyEndDt).format('YYYY-MM-DD'),
            crcyCd: charge.crcyCd!,
            specialCharge: charge.specialCharge!,
            supval: charge.supval ?? null,
            addtax: charge.addtax ?? null,
            remark: charge.remark ?? null,
          }
          await chargeService.updateCharge(targetCustChargeId, command)
          successMsg = '고객 수가가 수정되었습니다.'
        }
      } else {
        // 신규 등록 (기존 로직 유지)
        const command: ChargeCommand = {
          custMstId: charge.custMstId!,
          custCd: charge.custCd!,
          applyStartDt: dayjs(charge.applyStartDt).format('YYYY-MM-DD'),
          applyEndDt: dayjs(charge.applyEndDt).format('YYYY-MM-DD'),
          tstCd: charge.tstCd,
          crcyCd: charge.crcyCd!,
          stndPrice: charge.stndPrice ?? null,
          specialCharge: charge.specialCharge!,
          supval: charge.supval ?? null,
          addtax: charge.addtax ?? null,
          remark: charge.remark ?? null,
          lastApprStatCd: ApprovalStatus.COMPLETED,
        }
        await chargeService.registerCharge(command)
        successMsg = '고객 수가가 등록되었습니다.'
      }

      // 수가 불일치 의뢰 건수 확인
      let mismatchMsg = ''
      try {
        const { data: count } = await chargeService.getChargeMismatchCount({
          custCd: charge.custCd!,
          tstCd: charge.tstCd!,
          startDt: dayjs(charge.applyStartDt).format('YYYY-MM-DD'),
          endDt: dayjs(charge.applyEndDt).format('YYYY-MM-DD'),
          currentCharge: charge.specialCharge!,
        })
        if (count > 0) {
          mismatchMsg = `\n\n※ 적용기간 내 금액 적용되지 않은 의뢰 ${count}건 있습니다.`
        }
      } catch {
        // 실패 시 무시 - 저장은 이미 성공
      }

      openAlert('완료', `${successMsg}${mismatchMsg}`)
      onSuccess()
    } catch (error: any) {
      // ProblemDetail 에러 메시지 처리
      let problemDetail = error?.response?.data

      // 문자열로 반환된 경우 JSON 파싱
      if (typeof problemDetail === 'string') {
        try {
          problemDetail = JSON.parse(problemDetail)
        } catch (parseError) {
          // JSON 파싱 실패 시 무시
        }
      }

      const errorMessage =
        problemDetail?.detail ||
        problemDetail?.message ||
        '저장에 실패했습니다.'

      openAlert('오류', errorMessage)
    } finally {
      setIsSaving(false)
    }
  }

  const handleDelete = async () => {
    if (isDeleting) return // 중복 클릭 방지
    if (!targetCustChargeId) return

    if (periodType === 'PAST') {
      openAlert('삭제 불가', '과거 구간은 삭제할 수 없습니다.')
      return
    }

    const message =
      periodType === 'CURRENT'
        ? '이 수가 정보를 조기 종료하시겠습니까?'
        : '이 수가 정보를 삭제하시겠습니까?'

    const executeDelete = async () => {
      try {
        setIsDeleting(true)
        await chargeService.removeCharge(targetCustChargeId)

        const successMessage =
          periodType === 'CURRENT'
            ? '고객 수가가 조기 종료되었습니다.'
            : '고객 수가가 삭제되었습니다.'

        openAlert('완료', successMessage)
        onSuccess()
      } catch (error: any) {
        let problemDetail = error?.response?.data

        // 문자열로 반환된 경우 JSON 파싱
        if (typeof problemDetail === 'string') {
          try {
            problemDetail = JSON.parse(problemDetail)
          } catch (parseError) {
            console.error('Failed to parse error response:', parseError)
          }
        }

        const errorMessage =
          problemDetail?.detail ||
          problemDetail?.message ||
          '삭제에 실패했습니다.'

        openAlert('오류', errorMessage)
      } finally {
        setIsDeleting(false)
      }
    }

    openConfirm('확인', message, executeDelete)
  }

  // 고객 정보 메모이제이션으로 handleHistorySelect 안정화
  const custInfo = useMemo(
    () => ({
      custMstId: charge.custMstId,
      custNm: charge.custNm,
      custCd: charge.custCd,
    }),
    [charge.custMstId, charge.custNm, charge.custCd]
  )

  const handleHistorySelect = useCallback(
    (e: { value: ChargeResponse }) => {
      if (!e.value) return

      const today = dayjs().format('YYYY-MM-DD')
      const type = classifyPeriod(
        e.value.applyStartDt,
        e.value.applyEndDt,
        today
      )

      // 선택한 이력 데이터를 폼에 로드
      setCharge({
        ...e.value,
        ...custInfo, // 메모된 객체 사용
      })
      setSelectedHistory(e.value)
      setTargetCustChargeId(e.value.custChargeId)
      setPeriodType(type)
      setOriginalStartDt(e.value.applyStartDt)
    },
    [custInfo]
  )

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '적용시작일',
        field: 'applyStartDt',
        style: { width: '130px' },
      },
      {
        header: '적용종료일',
        field: 'applyEndDt',
        style: { width: '130px' },
      },
      {
        header: '통화코드',
        field: 'crcyCd',
        style: { width: '100px' },
        body: (rowData: ChargeResponse) =>
          currencyOptions.find(o => o.value === rowData.crcyCd)?.label ??
          rowData.crcyCd ??
          '',
      },
      {
        header: '특별수가',
        field: 'specialCharge',
        style: { width: '130px' },
        body: (rowData: ChargeResponse) =>
          rowData.specialCharge?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '공급가액',
        field: 'supval',
        style: { width: '130px' },
        body: (rowData: ChargeResponse) => rowData.supval?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '부가세액',
        field: 'addtax',
        style: { width: '130px' },
        body: (rowData: ChargeResponse) => rowData.addtax?.toLocaleString(),
        bodyStyle: { textAlign: 'right' },
      },
      {
        header: '메모',
        field: 'remark',
        bodyStyle: { textAlign: 'left' },
      },
    ],
    [currencyOptions]
  )

  const dtColumns2: ColumnProps[] = useMemo(
    () => [
      {
        header: '적용시작일',
        field: 'applyStartDt',
        style: { width: '130px' },
      },
      {
        header: '적용종료일',
        field: 'applyEndDt',
        style: { width: '130px' },
      },
      {
        header: '보험수가',
        field: 'insurePrice',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: StandardChargeResponse) =>
          rowData.insurePrice.toLocaleString(),
      },
      {
        header: '공급가액',
        field: 'supval',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: StandardChargeResponse) =>
          rowData.supval.toLocaleString(),
      },
      {
        header: '부가세액',
        field: 'addtax',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: StandardChargeResponse) =>
          rowData.addtax.toLocaleString(),
      },
      {
        header: '기준수가',
        field: 'stndPrice',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: StandardChargeResponse) =>
          rowData.stndPrice.toLocaleString(),
      },
      {
        header: '최저수가',
        field: 'lowestCharge',
        bodyStyle: { textAlign: 'right' },
        body: (rowData: StandardChargeResponse) =>
          rowData.lowestCharge.toLocaleString(),
      },
    ],
    []
  )

  return {
    charge,
    custOptions,
    tstCdOptions,
    isLoadingCust,
    isLoadingTstCd,
    currencyOptions,
    historyParams,
    standardChargeParams,
    isSaving,
    isDeleting,
    selectedHistory,
    periodType,
    targetCustChargeId,
    setFieldValue,
    handleChange,
    handleCustSelectChange,
    handleTstCdSelectChange,
    handleSave,
    handleDelete,
    handleHistorySelect,
    dtColumns,
    dtColumns2,
  }
}
