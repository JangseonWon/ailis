import {
  CustAutoCompleteResponse,
  CustAutoCompleteSearchParam,
  CustListResponse,
  CustResponse,
  CustSearchParam,
  SalsPicInfoAutoCompleteResponse,
  SalsPicInfoAutoCompleteSearchParam,
} from '@/core/dto/customer/customer.dto'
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

  getCustAutoCompleteList: async (
    // 고객테이블 자동완성 조회 API
    params: CustAutoCompleteSearchParam, // 자동완성용 CustAutoCompleteSearchParam
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustAutoCompleteResponse[]>> =>
    api.get(`/api/sals/custs/autoComplete`, params, headerParams),

  getSalsPicAutoCompleteList: async (
    // 고객테이블 자동완성 조회 API
    params: SalsPicInfoAutoCompleteSearchParam, // 자동완성용 SalsPicInfoAutoCompleteSearchParam
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SalsPicInfoAutoCompleteResponse[]>> =>
    api.get(`/api/sals/custs/sals-pics/autoComplete`, params, headerParams),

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
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> => {
    return api.get(`/api/base/departments/${departmentId}/users`, headerParams)
  },
}

export default customerService
