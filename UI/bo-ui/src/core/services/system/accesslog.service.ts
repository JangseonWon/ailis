import { Page, PageParams } from '@/core/dto/shared/shared.dto'
import { LoginLogResponse, LoginLogSearchParam, } from '@/core/dto/system/accesslog.dto'
import { api } from '@/hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const accessLogService = {
  getLoginLogs: async (
    params: LoginLogSearchParam & PageParams
  ): Promise<AxiosResponse<Page<LoginLogResponse>>> => {
    return await api.get(`/api/base/login-logs/users`, params)
  },

  getLoginLogsByUserId: async (
    params: LoginLogSearchParam &
      PageParams & { pathUserId: string; userId: string }
  ): Promise<AxiosResponse<Page<LoginLogResponse>>> => {
    const { pathUserId, ...queryParams } = params

    return await api.get(
      `/api/base/login-logs/users/${pathUserId}`,
      queryParams
    )
  },
}
