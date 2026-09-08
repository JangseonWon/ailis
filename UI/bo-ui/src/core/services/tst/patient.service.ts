import {
  PatientDocumentSearchParam, PatientDocumentStatusResponse,
  PatientHstResponse,
  PatientHstSearchParam,
} from '@/core/dto/tst/patient.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export interface PatientBatchLookupResult {
  tstReqDt: string
  tstReqNo: number
  patientId: string
  atchFileGrupId: string | null
}

const patientService = {
  // 수진자 히스토리 목록
  getPatientHstList: (
    params: PatientHstSearchParam
  ): Promise<AxiosResponse<PatientHstResponse[]>> => {
    return api.get('/api/req/rbs/patient-histories', params)
  },
  // 수진자 별 동의서 의뢰서 조회
  getPatientDocumentList: (
    params: PatientDocumentSearchParam
  ): Promise<AxiosResponse<PatientDocumentStatusResponse[]>> => {
    return api.get('/api/req/rbs/patients/document-status', params)
  },
  // 일괄 업로드용 수진자 조회
  batchLookup: (
    keys: Array<{ tstReqDt: string; tstReqNo: number }>
  ): Promise<AxiosResponse<PatientBatchLookupResult[]>> => {
    return api.post('/api/req/rbs/patients/batch-lookup', keys)
  },
}

export default patientService
