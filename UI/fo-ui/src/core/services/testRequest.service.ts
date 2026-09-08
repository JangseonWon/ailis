import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'
import type {
  LimsSendRuleInfo,
  TestRequestPatientResponse,
  TestRequestSearchParam,
  TstItemListResponse,
  TstItemSearchParam,
  TstItemSummaryResponse,
  TstRequestConfirmCommand,
  TstRequestDetailResponse,
  TstRequestSaveCommand,
  TstRequestSaveResponse,
  TstRequestUpdateCommand,
} from '@/core/dto/testRequest.dto'

const testRequestService = {
  getPatientList: (
    params?: TestRequestSearchParam,
  ): Promise<
    AxiosResponse<TestRequestPatientResponse[] | { content: TestRequestPatientResponse[] }>
  > => api.get('/api/tst/rbs/patients', params),

  saveTstRequest: (body: TstRequestSaveCommand): Promise<AxiosResponse<TstRequestSaveResponse>> =>
    api.post('/api/tst/fo-req/rbs/tst-request', body),

  getTstRequestDetail: (patientId: string): Promise<AxiosResponse<TstRequestDetailResponse>> =>
    api.get(`/api/tst/fo-req/rbs/tst-request/${patientId}`),

  updateTstRequest: (
    patientId: string,
    body: TstRequestUpdateCommand,
  ): Promise<AxiosResponse<void>> =>
    api.patch(`/api/tst/fo-req/rbs/tst-request/${patientId}`, body),

  confirmTstRequest: (
    patientId: string,
    body: TstRequestConfirmCommand,
  ): Promise<AxiosResponse<void>> =>
    api.patch(`/api/tst/fo-req/rbs/tst-request/${patientId}/confirm`, body),

  getTstItemList: (
    params?: TstItemSearchParam,
  ): Promise<AxiosResponse<{ content: TstItemListResponse[]; totalElements: number }>> =>
    api.get('/api/tst/fo-req/rbs/tst-items', params),

  getTstItemSummary: (
    params?: Omit<TstItemSearchParam, 'page' | 'size'>,
  ): Promise<AxiosResponse<TstItemSummaryResponse>> =>
    api.get('/api/tst/fo-req/rbs/tst-items/summary', params),

  deleteTstRequests: (patientIds: string[]): Promise<AxiosResponse<void>> =>
    api.remove('/api/tst/fo-req/rbs/tst-request', undefined, undefined, { data: patientIds }),

  deleteTstItems: (tstItemIds: string[]): Promise<AxiosResponse<void>> =>
    api.remove('/api/tst/fo-req/rbs/tst-items', undefined, undefined, { data: tstItemIds }),

  getLimsSendRules: (tstCds: string[]): Promise<AxiosResponse<LimsSendRuleInfo[]>> =>
    api.get('/api/tst/fo-req/rbs/lims-send-rules', { tstCds }),
}

export default testRequestService
