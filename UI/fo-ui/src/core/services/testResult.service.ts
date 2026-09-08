import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'
import type {
  FileNmPatternResponse,
  TstResultCsvResponse,
  TstResultDetailResponse,
  TstResultListResponse,
  TstResultMasterResponse,
  TstResultSearchParam,
  TstResultSubRstResponse,
  TstResultTstItemOption,
} from '@/core/dto/testResult.dto'

const testResultService = {
  getResultPage: (
    params?: TstResultSearchParam,
  ): Promise<AxiosResponse<{ content: TstResultListResponse[]; totalElements: number }>> =>
    api.get('/api/tst/result', params),

  getDetail: (
    tstReqDt: string,
    tstReqNo: number,
  ): Promise<AxiosResponse<TstResultDetailResponse>> =>
    api.get(`/api/tst/result/${tstReqDt}/${tstReqNo}/detail`),

  getMasterItems: (
    tstReqDt: string,
    tstReqNo: number,
  ): Promise<AxiosResponse<TstResultMasterResponse[]>> =>
    api.get(`/api/tst/result/${tstReqDt}/${tstReqNo}/items`),

  getSubResults: (
    tstReqDt: string,
    tstReqNo: number,
    tstCd: string,
  ): Promise<AxiosResponse<TstResultSubRstResponse[]>> =>
    api.get(`/api/tst/result/${tstReqDt}/${tstReqNo}/items/${tstCd}/sub-results`),

  getCsvData: (
    params?: TstResultSearchParam,
  ): Promise<AxiosResponse<TstResultCsvResponse[]>> =>
    api.get('/api/tst/result/csv', params),

  getTstItemOptions: (
    params?: Pick<TstResultSearchParam, 'startDt' | 'endDt' | 'dateType'>,
  ): Promise<AxiosResponse<TstResultTstItemOption[]>> =>
    api.get('/api/tst/result/search-items', params),

  getFileNmPattern: (): Promise<AxiosResponse<FileNmPatternResponse>> =>
    api.get('/api/tst/result/file-name-pattern'),
}

export default testResultService
