import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  ClinicalTestCodeResponse,
  ClinicalTestCodeSearchParam,
} from '@/core/dto/statistics/clinicalTestCode.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const clinicalTestCodeService = {
  // 임상검사코드 전체항목 목록 조회
  // GET /api/stat/clinical-test-code
  // bts_item JOIN bts_stnd_charge (최신 수가) + 관련 코드 조회
  getClinicalTestCodes: (
    params?: ClinicalTestCodeSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ClinicalTestCodeResponse[]>> => {
    return api.get(`/api/tst/stat/clinical-test-code`, params, headerParams)
  },
}

export default clinicalTestCodeService
