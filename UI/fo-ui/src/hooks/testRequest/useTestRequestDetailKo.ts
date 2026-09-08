import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import type { TstRequestDetailResponse } from '@/core/dto/testRequest.dto'
import testRequestService from '@/core/services/testRequest.service'
import { useApi } from '@/hooks/shared/api/useApi'

export function useTestRequestDetailKo() {
  const { patientId } = useParams<{ patientId: string }>()
  const [detail, setDetail] = useState<TstRequestDetailResponse | null>(null)

  const { callApi } = useApi<string, TstRequestDetailResponse>({
    api: (id) => testRequestService.getTstRequestDetail(id),
    onSuccess: (data) => setDetail(data),
  })

  useEffect(() => {
    if (patientId) callApi(patientId)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [patientId])

  return { detail, patientId }
}
