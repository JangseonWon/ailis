import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'

import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'
import {
  BusinessCodeRegisterCommand,
  BusinessCodeResponse,
  BusinessCodeSearchParam, BusinessCodeUpdateCommand
} from "@/core/dto/system/businessCode.dto";

const businessCodeService = {
  getBusinessCodesPage: (
    params: BusinessCodeSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<BusinessCodeResponse>>> =>
    api.get(`/api/base/business-codes`, params, headerParams),

  registerBusinessCode: (
    data: BusinessCodeRegisterCommand,
    headerParams?: HeaderParams
  ) => api.post(`/api/base/business-codes`, data, headerParams),

  updateBusinessCode: (
    cateCd: string,
    data: BusinessCodeUpdateCommand,
    headerParams?: HeaderParams
  ) => api.put(`/api/base/business-codes/${cateCd}`, data, headerParams),

}

export default businessCodeService
