import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { LoginLogResponse, LoginLogSearchParam, } from '@/core/dto/system/accesslog.dto'
import { api } from '@/hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const accessLogService = {
  getLoginLogs: async (
    params: LoginLogSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<LoginLogResponse>>> => {
    return await api.get(`/api/base/login-logs/users`, params, headerParams)
  },

  getLoginLogsByUserId: async (
    params: LoginLogSearchParam &
      PageParams & { pathUserId: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<LoginLogResponse>>> => {
    const { pathUserId, ...queryParams } = params

    return await api.get(
      `/api/base/login-logs/users/${pathUserId}`,
      queryParams,
      headerParams
    )
  },
}
