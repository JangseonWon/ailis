import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  PatientTatAnalysisResponse,
  PatientTatAnalysisSearchParam,
} from '@/core/dto/statistics/patientTatAnalysis.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const patientTatAnalysisService = {
  // 수진자별 TAT분석표 목록 조회 (검사의뢰일시 기준)
  // GET /api/stat/patient-tat
  // rbs_patient JOIN rbs_tst_item JOIN bts_item WHERE tst_req_dt BETWEEN startDt AND endDt
  getPatientTatAnalysis: (
    params: PatientTatAnalysisSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<PatientTatAnalysisResponse[]>> => {
    return api.get(`/api/tst/stat/patient-tat`, params, headerParams)
  },
}

export default patientTatAnalysisService
