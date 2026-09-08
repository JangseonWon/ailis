import {
  AgingAnalysisResponse,
  AgingAnalysisSearchParam,
} from '@/core/dto/bill/agingAnalysis.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const agingAnalysisService = {
  getAgingAnalysis: (
    params: AgingAnalysisSearchParam
  ): Promise<AxiosResponse<AgingAnalysisResponse[]>> =>
    api.get('/api/sals/billing/aging-analysis', params),

  downloadExcel: (
    params: AgingAnalysisSearchParam
  ): Promise<AxiosResponse<Blob>> =>
    api.get('/api/sals/billing/aging-analysis/excel', params, undefined, {
      responseType: 'blob',
    }),
}
