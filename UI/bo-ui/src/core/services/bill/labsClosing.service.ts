import { HeaderParams, Page } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export interface LabsClosingSearchParam {
  startDt: string
  endDt: string
  custCd?: string
  tstReqDt?: string
  startTstReqNo?: number
  endTstReqNo?: number
  labsCanYn?: boolean
  genomeCanYn?: boolean
  page?: number
  size?: number
}

export interface LabsClosingSummaryResponse {
  tstReqDt: string
  labsReqAmt: number
  genomeAmt: number
  difExceptCancel: number
  difIncludeCancel: number
}

export interface LabsClosingDetailResponse {
  reqStgId: string
  labsReqNo: string
  labsTstCd: string
  labsAmt: number
  labsCanYn: string
  genomeCustTstReqNo: string
  genomeTstCd: string
  genomeAmt: number
  genomeCanYn: string
  diffAmt: number
  cancelReason?: string
}

export interface LabsSyncCommand {
  startDt: string
  endDt: string
  custCd?: string
}

export interface SyncProgressEvent {
  current: number
  total: number
  done: boolean
  syncCount?: number
}

export const labsClosingService = {
  // 월별 요약 조회 (좌측 그리드) - 페이징
  getSummary: (
    params: LabsClosingSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<LabsClosingSummaryResponse>>> => {
    return api.get(
      `/api/req/billing/labs-closing/summary`,
      params,
      headerParams
    )
  },

  // 상세 목록 조회 (우측 그리드, 날짜 클릭 시) - 페이징
  getDetail: (
    params: LabsClosingSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<LabsClosingDetailResponse>>> => {
    return api.get(`/api/req/billing/labs-closing/detail`, params, headerParams)
  },

  // 요약 엑셀 다운로드
  summaryExcel: (
    params: LabsClosingSearchParam
  ): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/req/billing/labs-closing/summary/excel`, params, undefined, {
      responseType: 'blob',
    }),

  // 상세 엑셀 다운로드
  detailExcel: (params: LabsClosingSearchParam): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/req/billing/labs-closing/detail/excel`, params, undefined, {
      responseType: 'blob',
    }),

  // Labs 동기화 SSE 스트림
  syncLabsStream: async (
    params: LabsSyncCommand,
    onProgress: (event: SyncProgressEvent) => void
  ): Promise<void> => {
    const baseURL = import.meta.env.VITE_BO_GW_API_URL ?? ''
    const response = await fetch(
      `${baseURL}/api/req/billing/labs-closing/sync`,
      {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(params),
      }
    )

    if (!response.ok) throw new Error(`Sync failed: ${response.status}`)

    const reader = response.body!.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break
      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() ?? ''
      for (const line of lines) {
        if (line.startsWith('data:')) {
          try {
            onProgress(JSON.parse(line.slice(5).trim()))
          } catch {
            /* ignore */
          }
        }
      }
    }
  },
}
