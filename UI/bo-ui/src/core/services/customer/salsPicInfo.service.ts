import {
  SalsPicInfoCommand,
  SalsPicInfoResponse,
  SalsPicInfoSearchParam,
} from '@/core/dto/customer/salsPicInfo.dto'
import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const salsPicInfoService = {
  getSalsPicInfos: (
    params: PageParams & SalsPicInfoSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<SalsPicInfoResponse>>> => {
    return api.get('/api/sals/custs/sals-pics', params, headerParams)
  },

  getSalsPicInfoDetail: (
    salsPicId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SalsPicInfoResponse>> =>
    api.get(`/api/sals/custs/sals-pics/${salsPicId}`, undefined, headerParams),

  createSalsPicInfo: (
    command: SalsPicInfoCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SalsPicInfoResponse>> =>
    api.post(`/api/sals/custs/sals-pics`, command, headerParams),

  updateSalsPicInfo: (
    salsPicId: number,
    command: SalsPicInfoCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SalsPicInfoResponse>> =>
    api.put(`/api/sals/custs/sals-pics/${salsPicId}`, command, headerParams),

  deleteSalsPicInfo: (
    salsPicId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> =>
    api.remove(`/api/sals/custs/sals-pics/${salsPicId}`, headerParams),
}

export default salsPicInfoService
