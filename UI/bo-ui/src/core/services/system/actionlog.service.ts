import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import {
  ActionLogResponse,
  ActionLogSearchParam,
} from '@/core/dto/system/actionlog.dto'
import { api } from '@/hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const actionLogService = {
  searchActionLogs: async (
    params: ActionLogSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<ActionLogResponse>>> => {
    return await api.get(`/api/actionlog/action-logs`, params, headerParams)
  },
}
