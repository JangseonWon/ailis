import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'
import type {
  ExcelInfoResponse,
  ExcelProcessUploadResponse,
  ExcelReqInfoRegisterCommand,
  ExcelReqInfoRevalidateCommand,
  ExcelReqInfoRevalidateResponse,
  ExcelReqInfoRowInfo,
  IfFieldInfoResponse,
  TstRequestSaveResponse,
} from '@/core/dto/excelRequest.dto'

const excelRequestService = {
  /**
   * 엑셀 파일 물리적 업로드
   * POST /api/base/attachements/upload/EXCEL
   */
  uploadFile: (file: File): Promise<AxiosResponse<any>> =>
    api.post('/api/base/attachements/upload/REQ_EXCEL', { file }, undefined, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }),

  /**
   * 첨부파일 그룹 저장
   * POST /api/base/attachements
   */
  saveAttachedFiles: (data: any): Promise<AxiosResponse<any>> =>
    api.post('/api/base/attachements', data),

  /**
   * 엑셀 파일 업로드 및 파싱 처리
   * POST /api/tst/rbs/excel-info/process-upload
   */
  processUpload: (
    custCd: string,
    atchFileGrupId: string,
    headerParams?: Record<string, string>,
  ): Promise<AxiosResponse<ExcelProcessUploadResponse>> =>
    api.post(
      '/api/tst/req/rbs/excel-info/process-upload',
      { custCd, atchFileGrupId },
      headerParams,
    ),

  /**
   * 엑셀 파일 정보 삭제
   * POST /api/req/rbs/excel-info/delete
   */
  deleteExcelInfos: (excelInfoIds: string[]): Promise<AxiosResponse<any>> =>
    api.post('/api/tst/req/rbs/excel-info/delete', { excelInfoIds }),

  /**
   * 엑셀 파일 다운로드
   * GET /api/req/rbs/excel-info/download/{excelInfoId}
   */
  downloadExcelFile: (excelInfoId: string): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/tst/req/rbs/excel-info/download/${excelInfoId}`, undefined, undefined, {
      responseType: 'blob',
    }),

  /**
   * 고객코드로 파일 목록 조회
   * GET /api/req/rbs/excel-req-info/files
   */
  getFilesByCustCd: (
    custCd: string,
    params?: { reqCreateYn?: boolean; fromDt?: string; toDt?: string },
  ): Promise<AxiosResponse<ExcelInfoResponse[]>> =>
    api.get('/api/tst/req/rbs/excel-req-info/files', { custCd, ...params }),

  /**
   * 엑셀 파일 ID로 행 목록 조회
   * GET /api/req/rbs/excel-req-info/file/{excelInfoId}
   */
  getRowsByExcelInfoId: (excelInfoId: string): Promise<AxiosResponse<ExcelReqInfoRowInfo[]>> =>
    api.get(`/api/tst/req/rbs/excel-req-info/file/${excelInfoId}`),

  /**
   * 엑셀 의뢰 등록 (확정)
   * POST /api/req/rbs/excel-req-info/register
   */
  registerExcelRequest: (
    data: ExcelReqInfoRegisterCommand,
    headerParams?: Record<string, string>,
  ): Promise<AxiosResponse<TstRequestSaveResponse>> =>
    api.post('/api/tst/req/rbs/excel-req-info/register', data, headerParams),

  /**
   * 수정된 엑셀 행 재검증 및 저장
   * POST /api/req/rbs/excel-req-info/revalidate
   */
  revalidateRows: (
    data: ExcelReqInfoRevalidateCommand,
    headerParams?: Record<string, string>,
  ): Promise<AxiosResponse<ExcelReqInfoRevalidateResponse>> =>
    api.post('/api/tst/req/rbs/excel-req-info/revalidate', data, headerParams),

  /**
   * 고객코드로 엑셀 필드 목록 조회
   * GET /api/sals/custs/{custCd}/excel-fields
   */
  getExcelFieldsByCustCd: (custCd: string): Promise<AxiosResponse<IfFieldInfoResponse[]>> =>
    api.get(`/api/sals/custs/${custCd}/excel-fields`),
}

export default excelRequestService
