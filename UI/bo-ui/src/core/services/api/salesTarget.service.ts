import {
  salesTargetDetailResponse,
  salesTargetResponse,
  salesTargetSaveRequest,
  salesTargetSearchDto,
} from '@/core/dto/api/salesTarget.dto'
import { HeaderParams } from '@/core/dto/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const salesTargetService = {
  // 매출목표 조회 - 년도별 고객별 salesTeamCd별 집계
  getSalesTargets: (
    params?: salesTargetSearchDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<salesTargetResponse[]>> => {
    return api.get(`/api/sals/sales/targets`, params, headerParams)
  },

  // 매출목표 상세 조회 - custCd별 년월별 salesTeamCd별 집계
  getSalesTargetDetails: (
    params?: salesTargetSaveRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<salesTargetDetailResponse>> => {
    return api.get(`/api/sals/sales/targets/detail`, params, headerParams)
  },

  // 매출목표 등록
  saveSalesTargets: (
    params?: salesTargetSaveRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<salesTargetDetailResponse>> => {
    return api.post(`/api/sals/sales/targets`, params, headerParams)
  },

  // 매출목표 엑셀 다운로드
  getSalesTargetExcel: async (
    params: salesTargetSearchDto, // 페이지 조회용
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/sals/sales/targets/excel`, params, headerParams, {
      responseType: 'blob',
    }),
}
