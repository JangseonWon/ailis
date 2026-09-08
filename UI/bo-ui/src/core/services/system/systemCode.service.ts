import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto';
import {
  SysCodeAutoCompleteParam,
  SysCodeAutoCompleteResponse,
  SysCodeRegisterCommand,
  SysCodeSearchParam,
  SysCodeUpdateCommand,
  SystemCodeMap,
  SystemCodeResponse,
} from '@/core/dto/system/systemCode.dto'
import { api } from '@hooks/shared/api/useApi';
import { AxiosResponse } from 'axios';


const systemCodeService = {
  getSystemCodes: (
    upCds: string[],
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SystemCodeMap>> =>
    api.get(
      `/api/base/system-codes/by-cates`,
      { cateCds: upCds.join(',') },
      headerParams
    ),

  getSystemCodePage: (
    params: SysCodeSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<SystemCodeResponse>>> =>
    api.get(`/api/base/system-codes`, params, headerParams),

  registerSystemCode: (
    data: SysCodeRegisterCommand,
    headerParams?: HeaderParams
  ) => api.post(`/api/base/system-codes`, data, headerParams),

  updateSystemCode: (
    systemCd: string,
    data: SysCodeUpdateCommand,
    headerParams?: HeaderParams
  ) => api.put(`/api/base/system-codes/${systemCd}`, data, headerParams),

  // 공통코드 자동완성
  getSystemCodeAutoCompleteList: (
    params: {
      cateCd: string,
      keyword: SysCodeAutoCompleteParam,
    },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SysCodeAutoCompleteResponse[]>> =>
    api.get(`/api/base/system-codes/${params.cateCd}/auto-complete?keyword=${params.keyword}`, headerParams),
}

export default systemCodeService
