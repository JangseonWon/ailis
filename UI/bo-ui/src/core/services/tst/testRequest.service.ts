import { CustContactResponse } from '@/core/dto/customer/custContact.dto'
import { CustCdNmAutoCompleteResponse } from '@/core/dto/customer/customer.dto'
import { HeaderParams } from '@/core/dto/shared.dto'
import { Page } from '@/core/dto/shared/shared.dto'
import { UserResponse } from '@/core/dto/system/user.dto'
import {
  AdditionalInfo,
  PatientDetailResponse,
  RefItemResponse,
  RefItemSaveCommand,
  ResampleOrderCommand,
  ResampleOrderResponse,
  SampleDetail,
  TestRequestPatientResponse,
  TestRequestPatientSearchParam,
  TestRequestResponse,
  TestRequestSaveCommand,
  TstItemListResponse,
  TstItemListSearchParam,
  TstItemResponse,
  TstRequestSearchParam,
  TstSimpleItems,
} from '@/core/dto/tst/testRequest.dto'
import customerService from '@/core/services/customer/customer.service'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const testRequestService = {
  // 영업소 지점 목록 조회
  getDeptBusinessList: (): Promise<
    AxiosResponse<CustCdNmAutoCompleteResponse[]>
  > => {
    return api.get('/api/base/departments/search?deptTypeCd=DT_BC')
  },

  // 영업소 목록 조회
  getDeptCdList: (
    upDeptCd: string
  ): Promise<AxiosResponse<CustCdNmAutoCompleteResponse[]>> => {
    return api.get(
      // `/api/base/departments/simple-list?deptTypeCd=DT_SO&upDeptCd=${upDeptCd}`
      `/api/base/departments/search?deptTypeCd=DT_SO&upDeptCd=${upDeptCd}`
    )
  },

  ///고객 의뢰 가능 검사코드 목록
  getCustMstIdServiceList: (
    custMstId: string
  ): Promise<AxiosResponse<TstSimpleItems[]>> => {
    return api.get(`/api/sals/custs/${custMstId}/items`)
  },

  // 고객 목록 조회
  getCustList: (
    bzoffiCd: string
  ): Promise<AxiosResponse<CustCdNmAutoCompleteResponse[]>> => {
    return api.get(
      `/api/sals/custs/simple-list?bzoffiCd=${bzoffiCd}&custStatCd=CSST_N`
    )
  },

  // 수진자 목록 조회 (미사용)
  getTestRequestPatientList: (
    params: TestRequestPatientSearchParam
  ): Promise<AxiosResponse<TestRequestPatientResponse>> =>
    api.get(`/api/req/rbs/patients/list`, params),

  getTestRequestPatients: (
    params: TestRequestPatientSearchParam
  ): Promise<AxiosResponse<Page<TestRequestPatientResponse>>> =>
    api.get(`/api/req/rbs/patients`, params),

  getTstItemExcel: (
    params: TstItemListSearchParam
  ): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/req/rbs/tst-items/excel`, params, undefined, {
      responseType: 'blob',
    }),

  // 시검신청 의뢰목록 조회 (검사항목 기준)
  getTstItemListPage: (
    params: TstItemListSearchParam
  ): Promise<AxiosResponse<Page<TstItemListResponse>>> =>
    api.get(`/api/req/rbs/tst-items`, params),

  findRefItemsByTstReqDtAndTstReqNo: (
    tstReqDt: string,
    tstReqNo: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<RefItemResponse[]>> =>
    api.get(
      `/api/req/rbs/requests/${tstReqDt}/${tstReqNo}/ref-items`,
      headerParams
    ),

  saveRefItemsByTstReqDtAndTstReqNo: (
    tstReqDt: string,
    tstReqNo: string,
    body?: RefItemSaveCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> =>
    api.post(
      `/api/req/rbs/requests/${tstReqDt}/${tstReqNo}/ref-items`,
      body,
      headerParams
    ),

  resendGenomeApis: (
    tstReqDtNo: string,
    tstCd: string
  ): Promise<AxiosResponse<void>> =>
    api.post(`/api/lims/reports/${tstReqDtNo}/${tstCd}/resend`),

  deleteRefItemsByTstReqDtAndTstReqNo: (
    tstReqDt: string,
    tstReqNo: string,
    body: { refCds: string[]; hstCd: string; hstMemo?: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> =>
    api.remove(
      `/api/req/rbs/requests/${tstReqDt}/${tstReqNo}/ref-items`,
      undefined,
      headerParams,
      { data: body }
    ),

  // 영업소 조회
  getSalesOffices: (): Promise<AxiosResponse<any[]>> =>
    api.get(`/api/base/departments/search?deptTypeCd=DT_SO`),

  // 고객 연락처 목록
  getCustContacts: (
    custMstId: string
  ): Promise<AxiosResponse<Page<CustContactResponse>>> =>
    api.get(`/api/sals/custs/contacts?custMstId=${custMstId}&size=100`),

  //수진자 조회
  getTestRequestPatient: (
    tstReqDt: string,
    tstReqNo: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TestRequestResponse>> =>
    api.get(`/api/req/rbs/requests/${tstReqDt}/${tstReqNo}`, headerParams),

  // 등록자 자동완성 (사용자 검색)
  getCreatorAutoCompleteList: (params: {
    userIdNm: string
  }): Promise<AxiosResponse<any[]>> =>
    api.get('/api/base/users/autoComplete', params),

  // 영업담당자 자동완성 (영업사원 검색)
  // charge.service의 API와 동일한 엔드포인트 사용
  getSalsPicAutoCompleteList: (params: {
    empUserIdNm: string
  }): Promise<AxiosResponse<any[]>> =>
    api.get('/api/sals/custs/sals-pics/autoComplete', params),

  // 직접거래처 자동완성 (customer.service 재사용)
  getDirectAcctCdNmAutoCompleteList:
    customerService.getDirectAcctCdNmAutoCompleteList,

  // 재수탁거래처 자동완성 (customer.service 재사용)
  getCustCdNmAutoCompleteList: customerService.getCustCdNmAutoCompleteList,

  // 검사코드 자동완성 (tst-service 재사용)
  getTstCdAutoCompleteList: (params: {
    keyword: string
  }): Promise<AxiosResponse<any[]>> =>
    api.get('/api/tst/bts/item/auto-complete', params),

  // 워크리스트 자동완성
  getWrklstCdAutoCompleteList: (params: {
    wrklstCdNm: string
  }): Promise<AxiosResponse<any[]>> =>
    api.get('/api/tst/bbs/wrklist/autoComplete', params),

  // 워크리스트 심플 목록
  getWrklstSimpleList: (params?: {
    useYn?: boolean
  }): Promise<AxiosResponse<any[]>> =>
    api.get('/api/tst/bbs/wrklist/simple', params),

  // 수진자 상세 조회 (검사항목, 참조항목 포함)
  getPatientDetail: (
    patientId: string,
    config?: any
  ): Promise<AxiosResponse<PatientDetailResponse>> =>
    api.get(`/api/req/rbs/patients/${patientId}`, {}, config),

  // 수진자의 검사항목 조회
  getTstItemsByPatient: (
    tstReqDt: string, // YYYY-MM-DD 형식
    tstReqNo: number,
    config?: any // AbortController signal 전달용
  ): Promise<AxiosResponse<TstItemResponse[]>> =>
    api.get(`/api/req/rbs/tst-items/${tstReqDt}/${tstReqNo}`, {}, config),

  //코드별 검체 정보 조회
  getSampleDetailByTestCode: (
    tstCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SampleDetail[]>> =>
    api.get(`/api/tst/bts/spcm?tstCd=${tstCd}`, headerParams),

  //코드별 추가 등록 정보 조회
  getAdditionalInfoByTestCode: (
    tstCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<AdditionalInfo[]>> =>
    api.get(`/api/tst/bts/ref-item?tstCd=${tstCd}`, headerParams),

  //기존 의뢰 존재 체크
  checkRequestExists: (
    tstReqDt: string,
    tstReqNo: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<AdditionalInfo[]>> =>
    api.get(
      `/api/req/rbs/requests/validation/${tstReqDt}/${tstReqNo}`,
      headerParams
    ),

  saveRequest: (
    body?: TestRequestSaveCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> => {
    return api.put(`/api/req/rbs/requests`, body, headerParams)
  },

  // 리샘플 재의뢰 생성 (원 의뢰 복사 + 자동 채번 + TA0093 서버 주입)
  saveResampleOrder: (
    body: ResampleOrderCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ResampleOrderResponse>> =>
    api.post(`/api/req/rbs/requests/resample`, body, headerParams),

  // 미사용
  deleteTstRequests: (
    searchParams: TstRequestSearchParam[],
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> => {
    return api.remove(`/api/req/rbs/requests`, undefined, headerParams, {
      data: searchParams,
    })
  },

  // // 수진자 정보 수정
  // updatePatient: (
  //   patientId: string,
  //   command: PatientUpdateCommand
  // ): Promise<AxiosResponse<string>> =>
  //   api.put(`/api/req/rbs/patients/${patientId}`, command),

  // 수진자 파일그룹 업데이트 (미사용)
  updatePatientFileGroup: (
    patientId: string,
    fileGroupId: string | null,
    reqRegYn?: boolean,
    agmtRegYn?: boolean
  ): Promise<AxiosResponse<string>> =>
    api.patch(`/api/req/rbs/patients/file-group/${patientId}`, {
      fileGroupId,
      reqRegYn,
      agmtRegYn,
    }),

  // 재검 처리 (tst_req_stat_cd → RQST_R, retst_num + 1)
  bulkUpdateRetstStatus: (
    tstItemIds: string[]
  ): Promise<
    AxiosResponse<{ processedCount: number; skippedTstCds: string[] }>
  > => api.patch('/api/req/rbs/tst-items/retst', { tstItemIds }),
}

export default testRequestService
