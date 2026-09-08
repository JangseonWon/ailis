import {
  BankDepositResponse,
  BankDepositSearchParam,
  CardPaymentSearchParam,
  CollectionBillDetailResponse,
  CollectionBillResponse,
  CollectionLedgerResponse,
  CollectionListSearchParam,
  CollectionSearchParam,
  CollectionSendProgress,
  DeleteCollectionBillResponse,
  RegisterCollectionCommand,
  SendCollectionResponse,
  SendCollectionToErpCommand,
  UpdateClosingRequest,
  UpdateCollectionCommand,
  bankDepositResponse,
  bankSearchDto,
  cardPaymentResponse,
  cardSearchDto,
} from '@/core/dto/bill/collection.dto'
import { HeaderParams } from '@/core/dto/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const collectionService = {
  // 카드 입금내역 조회(modal)
  getCardPayments: (
    params?: cardSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<cardPaymentResponse[]>> => {
    return api.get(`/api/sals/collections/card-payments`, params, headerParams)
  },

  //입금 등록
  registerPaymnet: (
    params: RegisterCollectionCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CollectionBillResponse>> => {
    return api.post('/api/sals/collections', params, headerParams)
  },
  //입금 수정
  updateColbill: (
    params: { colbillId: string; request: UpdateCollectionCommand },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CollectionBillResponse>> => {
    return api.put(
      `/api/sals/collections/${params.colbillId}`,
      params.request,
      headerParams
    )
  },
  //입금 삭제
  deleteCollectionBill: (
    colibillId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeleteCollectionBillResponse>> => {
    return api.remove(`/api/sals/collections/${colibillId}`, headerParams)
  },

  // 입금 마감/마감해제
  setColbillClosing: (
    params: { colbillId: string; closingCd: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CollectionBillResponse>> => {
    return api.put(
      `/api/sals/collections/closing/${params.colbillId}`,
      { closingCd: params.closingCd },
      headerParams
    )
  },

  // 거래내역 조회
  getCollectionLedger: (
    params: { custCd: string; startDt?: string; endDt?: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CollectionLedgerResponse>> => {
    const { custCd, ...queryParams } = params
    return api.get(
      `/api/sals/collections/ledger/${custCd}`,
      queryParams,
      headerParams
    )
  },

  // 거래내역 엑셀 다운로드
  getCollectionLedgerExcel: (
    custCd: string,
    startDt?: string,
    endDt?: string
  ): Promise<AxiosResponse<Blob>> =>
    api.get(
      `/api/sals/collections/ledger/${custCd}/excel`,
      startDt || endDt ? { startDt, endDt } : undefined,
      undefined,
      { responseType: 'blob' }
    ),
  //ERP 전송 (SSE 스트림)
  sendCollectionToErpStream: async (
    params: SendCollectionToErpCommand,
    onProgress: (event: CollectionSendProgress) => void
  ): Promise<void> => {
    const baseURL = import.meta.env.VITE_BO_GW_API_URL ?? ''
    const response = await fetch(
      `${baseURL}/api/sals/collections/send-to-erp`,
      {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(params),
      }
    )

    if (!response.ok)
      throw new Error(`Collection ERP send failed: ${response.status}`)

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

  // 은행 입금내역 조회(modal)
  getBankDepositList: (
    params: bankSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<bankDepositResponse>> => {
    return api.get('/api/sals/collections/bank-deposits', params, headerParams)
  },

  //전체 입금 목록 조회
  getCollectionBills: (
    params: CollectionListSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CollectionBillResponse>> => {
    return api.get(`/api/sals/collections`, params, headerParams)
  },

  // 카드결제로 생성된 수금(colbill) 목록 조회
  getColbillsByCardPay: (
    params: { cardPayId: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CollectionBillResponse[]>> => {
    return api.get(
      `/api/sals/collections/card-payments/${params.cardPayId}/colbills`,
      undefined,
      headerParams
    )
  },

  // 은행입금으로 생성된 수금(colbill) 목록 조회
  getColbillsByBankDeposit: (
    params: { bankDepositId: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CollectionBillResponse[]>> => {
    return api.get(
      `/api/sals/collections/bank-deposits/${params.bankDepositId}/colbills`,
      undefined,
      headerParams
    )
  },

  // 수금 분배 상세 조회 (입금목록/거래내역 드릴다운 공용)
  getColbillDetails: (
    colbillId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CollectionBillDetailResponse[]>> => {
    return api.get(
      `/api/sals/collections/${colbillId}/details`,
      undefined,
      headerParams
    )
  },
}
