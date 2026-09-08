import {
  ChargeMismatchResponse,
  ChargeMismatchSearchParam,
  ChargeRecalcCommand,
} from '@/core/dto/bill/chargeRecalc.dto'
import {
  DemandRegisterResponse,
  DemandRequest,
  DemandResponse,
  DemandSearchDto,
  RecalculateBillingRequest,
  RecalculateBillingResponse,
  RequestResponse,
  RequestSearchDto,
  SalesSlipProgress,
  SendSalesStatementBatchResponse,
  UpdateDemandMemoRequest,
  UpdateDemandMemoResponse,
  UpdateRequestClosingMemoRequest,
  UpdateRequestClosingMemoResponse,
} from '@/core/dto/bill/customerBill.dto'
import { ExrtResponse } from '@/core/dto/customer/exrt.dto'
import { HeaderParams, Page } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const customerBillService = {
  // 청구 리스트 조회
  getDemandList: (
    params?: DemandSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DemandResponse[]>> => {
    return api.get(`/api/sals/billing/demands`, params, headerParams)
  },

  // 국내 청구 리스트 조회
  getDemandListDomestic: (
    params?: DemandSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DemandResponse[]>> => {
    return api.get(`/api/sals/billing/demands/domestic`, params, headerParams)
  },

  // 해외 청구 리스트 조회
  getDemandListForeign: (
    params?: DemandSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DemandResponse[]>> => {
    return api.get(`/api/sals/billing/demands/foreign`, params, headerParams)
  },

  // 의뢰내역 조회 (페이징)
  getRequestList: (
    params?: RequestSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<RequestResponse>>> => {
    return api.get(`/api/sals/billing/requests`, params, headerParams)
  },

  // 의뢰내역 전체 조회 (해외/환율 적용용)
  getRequestListAll: (
    params?: RequestSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<RequestResponse[]>> => {
    return api.get(`/api/sals/billing/requests/all`, params, headerParams)
  },

  // 청구수가 재마감
  recalculateBillingDemands: (
    params: RecalculateBillingRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<RecalculateBillingResponse>> => {
    return api.post(
      '/api/sals/billing/demands/recalculate',
      params,
      headerParams
    )
  },

  // 청구서 생성
  registerDemand: (
    params: DemandRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DemandRegisterResponse>> => {
    return api.post('/api/sals/billing/demands', params, headerParams)
  },

  // 청구서 취소
  deleteDemand: (
    params: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/sals/billing/demands/${params}`, null, headerParams)
  },

  // 매출전표 배치 생성 (SSE 스트림)
  registerSalesSlipBatchStream: async (
    params: { demandIds: string[] },
    onProgress: (event: SalesSlipProgress) => void
  ): Promise<void> => {
    const baseURL = import.meta.env.VITE_BO_GW_API_URL ?? ''
    const response = await fetch(
      `${baseURL}/api/sals/billing/demands/sales-statements/batch`,
      {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(params),
      }
    )

    if (!response.ok)
      throw new Error(`Sales slip batch failed: ${response.status}`)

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

  // 청구 메모 수정
  updateDemandMemo: (
    demandId: string,
    params: UpdateDemandMemoRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<UpdateDemandMemoResponse>> => {
    return api.patch(
      `/api/sals/billing/demands/${demandId}/memo`,
      params,
      headerParams
    )
  },

  // 마감메모 수정
  updateRequestClosingMemo: (
    tstItemId: string,
    params: UpdateRequestClosingMemoRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<UpdateRequestClosingMemoResponse>> => {
    return api.patch(
      `/api/req/rbs/tst-items/${tstItemId}/closing-memo`,
      params,
      headerParams
    )
  },

  // 국내 청구리스트 Excel 다운로드
  getDomesticDemandExcel: (
    params?: DemandSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> => {
    return api.get(
      `/api/sals/billing/demands/domestic/excel`,
      params,
      headerParams,
      {
        responseType: 'blob',
      }
    )
  },

  // 해외 청구리스트 Excel 다운로드
  getForeignDemandExcel: (
    params?: DemandSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> => {
    return api.get(
      `/api/sals/billing/demands/foreign/excel`,
      params,
      headerParams,
      {
        responseType: 'blob',
      }
    )
  },

  // 의뢰내역 Excel 다운로드
  getRequestExcel: (
    params?: RequestSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> => {
    return api.get(`/api/sals/billing/requests/excel`, params, headerParams, {
      responseType: 'blob',
    })
  },

  // 청구서 미리보기
  getDemandPreview: (): Promise<AxiosResponse<void>> => {
    return api.get(`/api/sals/billing/demands/invoice/preview`)
  },

  // 청구서 출력
  postDemandPrint: (
    params: any,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.post(
      `/api/sals/billing/demands/${params}/invoice/print`,
      null,
      headerParams
    )
  },

  // 수가 불일치 의뢰 목록 조회
  getChargeMismatchItems: (
    params: ChargeMismatchSearchParam
  ): Promise<AxiosResponse<ChargeMismatchResponse[]>> => {
    return api.get('/api/req/rbs/tst-items/charge-mismatch', params)
  },

  // 수가 재계산 일괄 갱신
  recalcDemandCharges: (
    command: ChargeRecalcCommand
  ): Promise<AxiosResponse<number>> => {
    return api.patch('/api/req/rbs/tst-items/charge-recalc', command)
  },
}
