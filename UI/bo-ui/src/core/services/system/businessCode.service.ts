import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import {
  BusinessCodeRegisterCommand,
  BusinessCodeResponse,
  BusinessCodeSearchParam,
  BusinessCodeUpdateCommand,
  BzValCreateCommand,
  BzValResponse,
  BzValSearchParam,
  BzValUpdateCommand,
} from '@/core/dto/system/businessCode.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const businessCodeService = {
  // ==================== BusinessCode API ====================
  getBusinessCodesPage: (
    params: BusinessCodeSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<BusinessCodeResponse>>> =>
    api.get(`/api/base/business-codes`, params, headerParams),

  // BusinessCode List (페이지네이션 없이 전체 리스트)
  getBusinessCodesList: (
    params: BusinessCodeSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BusinessCodeResponse[]>> =>
    api.get(`/api/base/business-codes`, params, headerParams),

  registerBusinessCode: (
    data: BusinessCodeRegisterCommand,
    headerParams?: HeaderParams
  ) => api.post(`/api/base/business-codes`, data, headerParams),

  updateBusinessCode: (
    cateCd: string,
    data: BusinessCodeUpdateCommand,
    headerParams?: HeaderParams
  ) => api.put(`/api/base/business-codes/${cateCd}`, data, headerParams),

  // ==================== BzVal API ====================
  // 목록 조회 (페이지네이션)
  getBzValList: (
    params: BzValSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<BzValResponse>>> =>
    api.get(`/api/base/bz-vals`, params, headerParams),

  // 단건 조회
  getBzValById: (
    bzValId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BzValResponse>> =>
    api.get(`/api/base/bz-vals/${bzValId}`, undefined, headerParams),

  // 분류코드별 조회 (Flow - 배열로 반환)
  getBzValByCateCd: (
    cateCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BzValResponse[]>> =>
    api.get(`/api/base/bz-vals/category/${cateCd}`, undefined, headerParams),

  // 개수 조회
  countBzVal: (
    params: BzValSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<number>> =>
    api.get(`/api/base/bz-vals/count`, params, headerParams),

  // 생성
  createBzVal: (
    data: BzValCreateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BzValResponse>> =>
    api.post(`/api/base/bz-vals`, data, headerParams),

  // 수정
  updateBzVal: (
    params: { bzValId: string; data: BzValUpdateCommand },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<BzValResponse>> =>
    api.put(`/api/base/bz-vals/${params.bzValId}`, params.data, headerParams),

  // 삭제
  deleteBzVal: (
    bzValId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<boolean>> =>
    api.remove(`/api/base/bz-vals/${bzValId}`, undefined, headerParams),
}

export default businessCodeService
