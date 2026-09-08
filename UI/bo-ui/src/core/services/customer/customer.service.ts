import {
  CustAutoCompleteSearchParam,
  CustCdNmAutoCompleteResponse,
  CustListResponse,
  CustRegisterCommand,
  CustResponse,
  CustSearchParam,
  DirectAcctCdNmAutoCompleteResponse,
  RprsCustCdNmAutoCompleteResponse,
  SalsPicInfoAutoCompleteResponse,
  SalsPicInfoAutoCompleteSearchParam,
  UserSearchParam,
} from '@/core/dto/customer/customer.dto'
import { ExcelConfigResponse } from '@/core/dto/customer/ifCustInfo.dto'
import { IfFieldInfoResponse } from '@/core/dto/customer/ifFieldInfo.dto'
import { HeaderParams, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const customerService = {
  getCustList: (
    params: CustSearchParam & PageParams, // 페이지 조회용
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustListResponse>> =>
    api.get(`/api/sals/custs`, params, headerParams),

  getCustExcel: async (
    params: CustSearchParam, // 페이지 조회용
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/sals/custs/excel`, params, headerParams, {
      responseType: 'blob',
    }),

  getCustBasic: (
    // 고객관리 기본정보 탭
    custMstId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustResponse>> =>
    api.get(`/api/sals/custs/${custMstId}`, undefined, headerParams),

  getCustSimpleList: (
    filterBySalesPic?: boolean
  ): Promise<AxiosResponse<CustCdNmAutoCompleteResponse[]>> =>
    api.get(
      '/api/sals/custs/simple',
      filterBySalesPic ? { filterBySalesPic: true } : undefined
    ),

  getCustCdNmAutoCompleteList: async (
    // 고객코드/명 자동완성 조회 API
    params: CustAutoCompleteSearchParam, // 자동완성용 CustAutoCompleteSearchParam
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustCdNmAutoCompleteResponse[]>> =>
    api.get(`/api/sals/custs/autoComplete/custCdNm`, params, headerParams),

  getRprsCustCdNmAutoCompleteList: async (
    // 대표고객코드/명 자동완성 조회 API
    params: CustAutoCompleteSearchParam, // 자동완성용 CustAutoCompleteSearchParam
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<RprsCustCdNmAutoCompleteResponse[]>> =>
    api.get(`/api/sals/custs/autoComplete/rprsCustCdNm`, params, headerParams),

  getSalsPicAutoCompleteList: async (
    // 담당사원 자동완성 조회 API
    params: SalsPicInfoAutoCompleteSearchParam, // 자동완성용 SalsPicInfoAutoCompleteSearchParam
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SalsPicInfoAutoCompleteResponse[]>> =>
    api.get(`/api/sals/custs/sals-pics/autoComplete`, params, headerParams),

  getDirectAcctCdNmAutoCompleteList: async (
    // 직접거래처코드/명 자동완성 조회 API
    params: CustAutoCompleteSearchParam, // 자동완성용 CustAutoCompleteSearchParam
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DirectAcctCdNmAutoCompleteResponse[]>> =>
    api.get(
      `/api/sals/custs/autoComplete/directAcctCdNm`,
      params,
      headerParams
    ),

  getSalesOffices: (
    // 영업소 가져오기
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any[]>> =>
    api.get(
      `/api/base/departments/search?deptTypeCd=DT_SO`,
      undefined,
      headerParams
    ),

  getUsersByDepartment: (
    // 부서별 유저 가져오기
    departmentId: string,
    params?: Partial<PageParams>,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> => {
    return api.get(
      `/api/base/departments/${departmentId}/users`,
      params,
      headerParams
    )
  },

  getUserList: (
    params: UserSearchParam & Partial<PageParams>,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> =>
    api.get(`/api/base/users`, params, headerParams),

  registerCust: (data: CustRegisterCommand, headerParams?: HeaderParams) =>
    api.post(`/api/sals/custs`, data, headerParams),

  updateCust: (
    custMstId: string | undefined,
    data: Omit<
      CustResponse,
      'creator' | 'custMstId' | 'createDtime' | 'updateDtime' | 'updater'
    >,
    headerParams?: HeaderParams
  ) => api.put(`/api/sals/custs/${custMstId}`, data, headerParams),

  updateCustAtchFile: (
    custMstId: string,
    atchFileGrupId: string | null,
    headerParams?: HeaderParams
  ) =>
    api.patch(
      `/api/sals/custs/attach-file/${custMstId}`,
      { atchFileGrupId },
      headerParams
    ),

  updateCustReqIfMethod: (
    custMstId: string,
    data: {
      reqMethodCd: string | null
      reqIfTypeCd: string | null
      excelReqProcCd: string | null
    },
    headerParams?: HeaderParams
  ) =>
    api.patch(`/api/sals/custs/req-if-method/${custMstId}`, data, headerParams),

  checkErpCustCd: (
    data: { customers: { stcd1: string }[] },
    headerParams?: HeaderParams
  ) => api.post('/api/sals/sap/rfc/customer-if-labs', data, headerParams),

  checkDuplicateCustCd: async (
    custCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<boolean>> =>
    api.get(`/api/sals/custs/validation/${custCd}`, undefined, headerParams),

  /**
   * 고객별 엑셀 연동 설정 조회 (req-service 경유)
   * headerInclYn: 헤더 포함 여부
   * skipRowCnt: 건너뛸 행 수
   */
  getInterfaceConfigByCustCd: async (
    custCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExcelConfigResponse>> =>
    api.get(
      `/api/req/rbs/custs/by-cust-cd/${custCd}/interface-config`,
      undefined,
      headerParams
    ),

  /**
   * 고객별 엑셀 필드 정보 조회 (req-service 경유)
   * colIdx, colType, targetPath, statDtlCd, ifFieldExps 포함
   */
  getExcelFieldsByCustCd: async (
    custCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<IfFieldInfoResponse[]>> =>
    api.get(
      `/api/req/rbs/custs/by-cust-cd/${custCd}/excel-fields`,
      undefined,
      headerParams
    ),
}

export default customerService
