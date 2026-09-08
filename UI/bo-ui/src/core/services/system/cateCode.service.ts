import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import {
  CateCodeRegisterCommand,
  CateCodeResponse,
  CateCodeSearchParam,
  CateCodeUpdateCommand,
} from '@/core/dto/system/cateCode.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const cateCodeService = {
  getCateCodesPage: (
    params: CateCodeSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<CateCodeResponse>>> =>
    api.get(`/api/base/cate_codes`, params, headerParams),

  registerCateCode: (
    data: CateCodeRegisterCommand,
    headerParams?: HeaderParams
  ) => api.post(`/api/base/cate_codes`, data, headerParams),

  updateCateCode: (
    cateCd: string,
    data: CateCodeUpdateCommand,
    headerParams?: HeaderParams
  ) => api.put(`/api/base/cate_codes/${cateCd}`, data, headerParams),

}

export default cateCodeService
