import { Page } from '@/core/dto/shared/shared.dto'
import {
  LimsFailRetryCommand,
  LimsSendFailResponse,
  LimsSendFailSearchParam,
} from '@/core/dto/tst/limsSendFail.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const limsSendFailService = {
  getLimsSendFailList: (
    params: LimsSendFailSearchParam
  ): Promise<AxiosResponse<Page<LimsSendFailResponse>>> =>
    api.get('/api/req/rbs/lims-fail-logs', params),

  retryLimsFailLogs: (
    data: LimsFailRetryCommand
  ): Promise<AxiosResponse<void>> =>
    api.post('/api/req/rbs/lims-fail-logs/retry', data),
}

export default limsSendFailService
