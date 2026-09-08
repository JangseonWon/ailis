import dayjs from 'dayjs'
import { useCallback, useEffect, useState } from 'react'
import type {
  TstItemListResponse,
  TstItemSearchParam,
  TstItemSummaryResponse,
} from '@/core/dto/testRequest.dto'
import testRequestService from '@/core/services/testRequest.service'
import { useApi } from '@/hooks/shared/api/useApi'

type FormValues = {
  startTstReqDt: string
  endTstReqDt: string
  patNm: string
  tstReqStatCd: string
}

export type SummaryKey = 'total' | 'pendingApproval' | 'approval' | 'inProgress' | 'completed'

const SUMMARY_FILTER: Record<SummaryKey, Pick<TstItemSearchParam, 'tstReqStatCd' | 'tstReqStatCds'>> = {
  total: {},
  pendingApproval: { tstReqStatCd: 'RQST_W' },
  approval: { tstReqStatCd: 'RQST_S' },
  inProgress: { tstReqStatCds: ['RQST_A', 'RQST_M', 'RQST_R', 'RQST_LM'] },
  completed: { tstReqStatCds: ['RQST_C', 'RQST_F'] },
}

const getInitialValues = (): FormValues => ({
  startTstReqDt: dayjs().subtract(7, 'day').format('YYYY-MM-DD'),
  endTstReqDt: dayjs().format('YYYY-MM-DD'),
  patNm: '',
  tstReqStatCd: '',
})

const useTestRequestEn = () => {
  const [values, setValues] = useState<FormValues>(getInitialValues())
  const [dataList, setDataList] = useState<TstItemListResponse[]>([])
  const [totalElements, setTotalElements] = useState<number>(0)
  const [activeSummaryKey, setActiveSummaryKey] = useState<SummaryKey | null>(null)
  const [summary, setSummary] = useState<TstItemSummaryResponse>({
    total: 0,
    pendingApproval: 0,
    approval: 0,
    inProgress: 0,
    completed: 0,
  })
  const [selectedItems, setSelectedItems] = useState<TstItemListResponse[]>([])

  const { callApi: callList } = useApi<TstItemSearchParam, any>({
    api: (params) => testRequestService.getTstItemList(params),
    onSuccess: (data) => {
      setDataList(data ?? [])
      setTotalElements(data?.length ?? 0)
    },
  })

  const { callApi: callSummary } = useApi<Omit<TstItemSearchParam, 'page' | 'size'>, any>({
    api: (params) => testRequestService.getTstItemSummary(params),
    onSuccess: (data) => {
      if (data) setSummary(data)
    },
  })

  const buildBaseParams = useCallback(
    (params: FormValues): Omit<TstItemSearchParam, 'page' | 'size' | 'tstReqStatCd' | 'tstReqStatCds'> => ({
      startTstReqDt: params.startTstReqDt || undefined,
      endTstReqDt: params.endTstReqDt || undefined,
      patNm: params.patNm || undefined,
    }),
    [],
  )

  const buildListParams = useCallback(
    (
      params: FormValues,
      summaryKey: SummaryKey | null,
    ): TstItemSearchParam => {
      const base = buildBaseParams(params)
      // summary 카드 필터가 활성화된 경우 해당 필터 적용, 아니면 폼의 tstReqStatCd 사용
      const statusFilter =
        summaryKey !== null
          ? SUMMARY_FILTER[summaryKey]
          : { tstReqStatCd: params.tstReqStatCd || undefined }
      return { ...base, ...statusFilter }
    },
    [buildBaseParams],
  )

  const search = useCallback(
    (params: FormValues, summaryKey: SummaryKey | null = null) => {
      callList(buildListParams(params, summaryKey))
      const summaryParams = {
        ...buildBaseParams(params),
        tstReqStatCd: params.tstReqStatCd || undefined,
      }
      callSummary(summaryParams)
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [],
  )

  useEffect(() => {
    search(getInitialValues(), null)
  }, [search])

  const handleSubmit = useCallback(() => {
    setActiveSummaryKey(null)
    search(values, null)
  }, [search, values])

  const handleSummaryClick = useCallback(
    (key: SummaryKey) => {
      const nextKey = activeSummaryKey === key || key === 'total' ? null : key
      setActiveSummaryKey(nextKey)
      callList(buildListParams(values, nextKey))
    },
    // eslint-disable-next-line react-hooks/exhaustive-deps
    [activeSummaryKey, values, buildListParams],
  )

  const handleDelete = useCallback(async () => {
    if (selectedItems.length === 0) return

    const grouped = selectedItems.reduce<Record<string, TstItemListResponse[]>>((acc, row) => {
      ;(acc[row.patientId] ??= []).push(row)
      return acc
    }, {})

    const patientIdsToDelete: string[] = []
    const itemIdsToDelete: string[] = []

    for (const [patientId, items] of Object.entries(grouped)) {
      const allItemsForPatient = dataList.filter((d) => d.patientId === patientId)
      if (allItemsForPatient.length === items.length) {
        patientIdsToDelete.push(patientId)
      } else {
        items.forEach((item) => itemIdsToDelete.push(item.tstItemId))
      }
    }

    if (patientIdsToDelete.length > 0) {
      await testRequestService.deleteTstRequests(patientIdsToDelete)
    }
    if (itemIdsToDelete.length > 0) {
      await testRequestService.deleteTstItems(itemIdsToDelete)
    }

    setSelectedItems([])
    callList(buildListParams(values, activeSummaryKey))
    const summaryParams = {
      ...buildBaseParams(values),
      tstReqStatCd: values.tstReqStatCd || undefined,
    }
    callSummary(summaryParams)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedItems, dataList, values, activeSummaryKey, buildListParams, buildBaseParams])

  const handleReset = useCallback(() => {
    const initial = getInitialValues()
    setValues(initial)
    setActiveSummaryKey(null)
    search(initial, null)
  }, [search])

  const handleChange = (e: any) => {
    const name: string = e.target?.name ?? e.name
    const value = e.target?.value ?? e.value
    if (value instanceof Date) {
      const formatted = dayjs(value).format('YYYY-MM-DD')
      setValues((prev) => {
        return { ...prev, [name]: formatted }
      })
    } else {
      setValues((prev) => ({ ...prev, [name]: value ?? '' }))
    }
  }

  return {
    values,
    dataList,
    totalElements,
    summary,
    activeSummaryKey,
    selectedItems,
    setSelectedItems,
    handleChange,
    handleSubmit,
    handleSummaryClick,
    handleReset,
    handleDelete,
  }
}

export default useTestRequestEn
