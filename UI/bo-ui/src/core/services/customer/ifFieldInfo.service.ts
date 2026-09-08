import {
  IfFieldInfoAutoCompleteResponse,
  IfFieldInfoResponse,
} from '@/core/dto/customer/ifFieldInfo.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const ifFieldInfoService = {
  /**
   * 연동 필드 전체 목록 조회 (드롭다운용)
   */
  getIfFieldInfoList: (): Promise<AxiosResponse<IfFieldInfoResponse[]>> =>
    api.get('/api/sals/excel-fields'),

  /**
   * 연동 필드 자동완성 조회
   */
  getIfFieldInfoAutoCompleteList: (params: {
    ifFieldNm?: string
  }): Promise<AxiosResponse<IfFieldInfoAutoCompleteResponse[]>> =>
    api.get('/api/sals/excel-fields/autocomplete', params),
}

export default ifFieldInfoService
