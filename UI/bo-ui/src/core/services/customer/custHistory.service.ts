import {api} from '@hooks/shared/api/useApi'
import {AxiosResponse} from 'axios'
import {
  CustomerHistoryDetailResponse,
  CustomerHistoryResponse,
  CustomerHistorySearchParam
} from "@/core/dto/customer/customerHistory.dto";

const custHistoryService = {
  getCustHistory: (
      params: CustomerHistorySearchParam
  ): Promise<AxiosResponse<CustomerHistoryResponse>> =>
    api.get(`/api/sals/custs/logs`, params),

  getCustDetailHistory: (
      logId: string,
  ): Promise<AxiosResponse<CustomerHistoryDetailResponse>> =>
      api.get(`/api/sals/custs/logs/${logId}`),

  putCustHistoryRecover: (
      logId: string,
  ): Promise<AxiosResponse<CustomerHistoryDetailResponse>> =>
      api.put(`/api/sals/custs/logs/recover/${logId}`),
}

export default custHistoryService
