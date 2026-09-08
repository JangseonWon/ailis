import {
  CreateEstimateCommand,
  DeleteEstimateResponse,
  EstimateItemResponse,
  EstimateResponse,
  EstimateSearch,
  UpdateEstimateCommand,
} from '@/core/dto/bill/estimate.dto'
import { HeaderParams } from '@/core/dto/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const estimateService = {
  // 견적서 목록 조회
  getEstimateList: (
    params: EstimateSearch,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<EstimateResponse>> => {
    return api.get(`/api/sals/estimates`, params, headerParams)
  },
  // 견적서 상세 조회
  getEstimateDetail: (
    estimateId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<EstimateResponse>> => {
    return api.get(`/api/sals/estimates/${estimateId}`, headerParams)
  },
  createEstimate: (
    params: CreateEstimateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.post(`/api/sals/estimates`, params, headerParams)
  },
  updateEstimate: (
    params: { estimateId: string; body: UpdateEstimateCommand },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<EstimateResponse>> => {
    return api.put(
      `/api/sals/estimates/${params.estimateId}`,
      params.body,
      headerParams
    )
  },
  deleteEstimate: (
    estimateId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DeleteEstimateResponse>> => {
    return api.remove(`/api/sals/estimates/${estimateId}`, headerParams)
  },
  printEstimate: (
    estimateId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.post(`/api/sals/estimates/${estimateId}/print`, headerParams)
  },
}

export default estimateService
