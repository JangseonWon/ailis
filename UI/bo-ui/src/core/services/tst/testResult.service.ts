import { HeaderParams, Page } from '@/core/dto/shared/shared.dto'
import {
  DeliveryRequest,
  DeliveryResult,
  TestReportUpdateRequest,
  TestResultDetailResponse,
  TestResultListResponse,
  TestResultSearchParam,
} from '@/core/dto/tst/testResult.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const testResultService = {
  /**
   * 검사결과 목록 조회
   */
  searchTestResults: (
    params: TestResultSearchParam
  ): Promise<AxiosResponse<Page<TestResultListResponse>>> =>
    api.get('/api/tst/bts/tst-report', params),

  /**
   * 검사결과 보고서 수정
   */
  updateTestReport: (
    params: TestReportUpdateRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestResultDetailResponse>> =>
    api.put(
      `/api/tst/bts/tst-report/${params.tstReportId}`,
      params,
      headerParams
    ),

  /**
   * 검사결과 상세 조회
   */
  getTestResult: (
    reportId: string
  ): Promise<AxiosResponse<TestResultDetailResponse>> =>
    api.get(`/api/tst/bts/tst-report/${reportId}`),

  /**
   * 보고서 파일 다운로드 (Blob)
   */
  downloadReportFile: (reportId: string): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/tst/bts/tst-report/${reportId}/file`, undefined, undefined, {
      responseType: 'blob',
    }),

  /**
   * 보고서 파일 URL 생성 (미리보기용)
   */
  getReportFileUrl: (filePath: string): string => {
    const baseUrl =
      import.meta.env.VITE_BO_GW_API_URL || 'http://localhost:8001'
    return `${baseUrl}/tst-service/api/files/${filePath}`
  },

  /**
   * 배포 처리
   */
  deliverReport: (
    reportId: string,
    request: DeliveryRequest
  ): Promise<AxiosResponse<DeliveryResult>> =>
    api.post(`/api/tst/bts/tst-report/${reportId}/deliver`, request),

  /**
   * 검사결과 목록 엑셀 다운로드
   */
  getTestResultExcel: (
    params: TestResultSearchParam
  ): Promise<AxiosResponse<Blob>> =>
    api.get('/api/tst/bts/tst-report/excel', params, undefined, {
      responseType: 'blob',
    }),
}

export default testResultService
