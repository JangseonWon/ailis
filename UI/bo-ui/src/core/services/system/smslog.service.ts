import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { SmsLogResponse, SmsLogSearchParam } from '@/core/dto/system/smslog.dto'
import { api } from '@/hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const smsLogService = {
  searchSmsLogs: async (
    params: SmsLogSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<SmsLogResponse>>> => {
    return await api.get(`/api/base/sms-logs`, params, headerParams)
  },
  getSmsLogExcel: async (
    params: SmsLogSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> => {
    return await api.get(`/api/base/sms-logs/excel`, params, headerParams, {
      responseType: 'blob',
    })
  },
}
