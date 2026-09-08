import {AxiosResponse} from "axios";
import {api} from "@hooks/shared/api/useApi";
import {ApiRequestSearchParam, ApiRequestsResponse} from "@/core/dto/tst/apiRequests.dto";

const apiRequestService = {
  // 연동 의뢰 목록 조회
  getApiRequestsList: (
    params: ApiRequestSearchParam
  ): Promise<AxiosResponse<ApiRequestsResponse[]>> => {
    return api.get(`/api/req/rbs/api-requests`, params)
  },

  // 연동 의뢰 목록 Excel 다운로드
  downloadApiRequestsExcel: (
    params: ApiRequestSearchParam
  ): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/req/rbs/api-requests/excel`, params, undefined, {
      responseType: 'blob',
    }),

  //외부 의뢰 등록 및 수정
  insertEternalRequest: (
    apiRequestIds: string[]
  ): Promise<AxiosResponse<any>> => {
    return api.post(`/api/req/rbs/api-requests/register`, { apiRequestIds })
  },

  // Labs 검사 속성코드 동기화
  syncLabsTstAttrCd: (): Promise<AxiosResponse<{ syncedCount: number }>> => {
    return api.post(`/api/req/rbs/labs-tst-attr-cd/sync`)
  },

}

export default apiRequestService