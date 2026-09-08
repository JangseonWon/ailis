import {
  CustAutoCompleteSearchParam,
  CustCdNmAutoCompleteResponse,
  MyCustBasicResponse,
} from '@/core/dto/customer/customer.dto'
import { HeaderParams, Page } from '@/core/dto/shared/shared.dto'
import {
  ExcelInfoDeleteResponse,
  ExcelInfoResponse,
  ExcelReqInfoListResponse,
  ExcelReqInfoRegisterCommand,
  ExcelReqInfoResponse,
  ExcelReqInfoRevalidateCommand,
  ExcelReqInfoRevalidateResponse,
  ExcelReqInfoSearchParam,
  ExcelReqInfoSubmitCommand,
  ExcelReqInfoSubmitResponse,
  ExcelReqInfoUpdateCommand,
  ProcessUploadResponse,
  TstRequestSaveResponse,
  ValidateTstMappingRequest,
  ValidateTstMappingResponse,
} from '@/core/dto/tst/excelReqInfo.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosRequestConfig, AxiosResponse } from 'axios'

export interface HeaderParam extends AxiosRequestConfig {
  pageUrl?: string
}

const excelReqInfoService = {
  /**
   * 엑셀 파일 업로드 및 파싱 처리
   * POST /api/req/rbs/excel-info/process-upload
   */
  processUpload: (
    custCd: string,
    atchFileGrupId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ProcessUploadResponse>> =>
    api.post(
      '/api/req/rbs/excel-info/process-upload',
      { custCd, atchFileGrupId },
      headerParams
    ),

  /**
   * 엑셀 파일 정보 일괄 삭제
   * POST /api/req/rbs/excel-info/delete
   */
  deleteExcelInfos: (
    excelInfoIds: string[],
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExcelInfoDeleteResponse>> =>
    api.post('/api/req/rbs/excel-info/delete', { excelInfoIds }, headerParams),

  /**
   * 엑셀 업로드 건 ID로 엑셀 행 조회
   * GET /api/req/rbs/excel-req-info/file/{excelInfoId}
   */
  getExcelReqInfosByExcelInfoId: (
    excelInfoId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExcelReqInfoResponse[]>> =>
    api.get(
      `/api/req/rbs/excel-req-info/file/${excelInfoId}`,
      undefined,
      headerParams
    ),

  /**
   * 고객코드로 파일 목록 조회
   * GET /api/rbs/excel-req-info/files
   */
  getExcelInfoList: (
    params: { custCd: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExcelInfoResponse[]>> =>
    api.get(`/api/req/rbs/excel-req-info/files`, params, headerParams),

  /**
   * 엑셀 의뢰 정보 목록 조회
   * GET /api/req/rbs/excel-req-info
   */
  getExcelReqInfos: (
    params?: ExcelReqInfoSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<ExcelReqInfoListResponse>>> =>
    api.get('/api/req/rbs/excel-req-info', params, headerParams),

  /**
   * 엑셀 행 수정
   * PATCH /api/req/rbs/excel-req-info/{excelReqInfoId}
   */
  updateExcelReqInfo: (
    excelReqInfoId: string,
    data: ExcelReqInfoUpdateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExcelReqInfoResponse>> =>
    api.patch(
      `/api/req/rbs/excel-req-info/${excelReqInfoId}`,
      data,
      headerParams
    ),

  /**
   * 엑셀 행 삭제
   * DELETE /api/req/rbs/excel-req-info/{excelReqInfoId}
   */
  deleteExcelReqInfo: (
    excelReqInfoId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/req/rbs/excel-req-info/${excelReqInfoId}`, headerParams),

  /**
   * 엑셀 행 최종 전송 (rbs_patient 등록)
   * POST /api/req/rbs/excel-req-info/submit
   */
  submit: (
    data: ExcelReqInfoSubmitCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExcelReqInfoSubmitResponse>> =>
    api.post('/api/req/rbs/excel-req-info/submit', data, headerParams),

  /**
   * 엑셀 의뢰 등록 (확정)
   * POST /api/req/rbs/excel-req-info/register
   * - 개별 의뢰를 rbs_patient에 직접 등록
   */
  registerExcelRequest: (
    data: ExcelReqInfoRegisterCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TstRequestSaveResponse>> =>
    api.post('/api/req/rbs/excel-req-info/register', data, headerParams),

  /**
   * 수정된 엑셀 행 재검증 및 저장
   * POST /api/req/rbs/excel-req-info/revalidate
   */
  revalidateRows: (
    data: ExcelReqInfoRevalidateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExcelReqInfoRevalidateResponse>> =>
    api.post('/api/req/rbs/excel-req-info/revalidate', data, headerParams),

  // ================= TST 페이지 내 고객정보 API =================

  getMyCustList: (
    // 내 고객 목록 조회 (권한 기반 필터링)
    params: CustAutoCompleteSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<MyCustBasicResponse[]>> =>
    api.get(`/api/req/rbs/custs`, params, headerParams),

  getMyCustCdNmAutoCompleteList: async (
    // 내 고객코드/명 자동완성 조회 (권한 기반 필터링)
    params: CustAutoCompleteSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustCdNmAutoCompleteResponse[]>> =>
    api.get(`/api/req/rbs/custs/autoComplete/custCdNm`, params, headerParams),

  /**
   * 고객 검사코드 일괄 유효성 검사
   */
  validateCustTstMappings: (
    data: ValidateTstMappingRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ValidateTstMappingResponse>> =>
    api.post('/api/req/rbs/cust-tst-mapping-validations', data, headerParams),
}

export default excelReqInfoService
