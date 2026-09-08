import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  WorklistItemResponse,
  WorklistItemSearchParam,
} from '@/core/dto/statistics/worklist.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const worklistItemSearchService = {
  // 워크리스트 항목별 이전자료 목록 조회
  getWorklistItems: (
    params?: WorklistItemSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<WorklistItemResponse[]>> => {
    return api.get(`/api/tst/stat/wrklist-itm`, params, headerParams)
  },
  // 워크리스트 항목별 이전자료 엑셀 다운로드
  getWorklistItemsExcel: (
    params?: WorklistItemSearchParam
  ): Promise<AxiosResponse<Blob>> => {
    return api.get(`/api/tst/stat/wrklist-itm/excel`, params, undefined, {
      responseType: 'blob',
    })
  },
}

export default worklistItemSearchService
