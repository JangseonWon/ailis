import {
  ReqRstIfMethodCommand,
  ReqRstIfMethodResponse,
} from '@/core/dto/customer/reqRstIfMethod.dto'
import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const reqRstIfMethodService = {
  getCurrentReqRstIfMethod: (
    custMstId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ReqRstIfMethodResponse | null>> =>
    api.get(
      `/api/sals/custs/rst-if-method/${custMstId}`,
      undefined,
      headerParams
    ),

  // 연동정보 저장 (이력 관리 자동 처리)
  saveReqRstIfMethod: (
    command: ReqRstIfMethodCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ReqRstIfMethodResponse>> =>
    api.post('/api/sals/custs/rst-if-method', command, headerParams),
}

export default reqRstIfMethodService
