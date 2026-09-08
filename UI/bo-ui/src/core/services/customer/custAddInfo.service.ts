import {
  CustAddInfoCommand,
  CustAddInfoResponse,
} from '@/core/dto/customer/custAddInfo.dto'
import { Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const custAddInfoService = {
  // 고객 추가정보 목록 조회 (페이지네이션)
  getCustAddInfoList: (
    custMstId: string,
    params: PageParams
  ): Promise<AxiosResponse<Page<CustAddInfoResponse>>> =>
    api.get(`/api/sals/custs/add-info?custMstId=${custMstId}`, params),

  // 고객 마스터 ID로 추가 정보 조회 (단일)
  getCustAddInfo: (
    custMstId: string
  ): Promise<AxiosResponse<CustAddInfoResponse>> =>
    api.get(`/api/sals/custs/add-info/${custMstId}`),

  // 추가 정보 상세 조회 (ID 기준)
  getCustAddInfoDetail: (
    custAddInfoId: number
  ): Promise<AxiosResponse<CustAddInfoResponse>> =>
    api.get(`/api/sals/custs/add-info/${custAddInfoId}`),

  // 추가 정보 생성
  createCustAddInfo: (
    command: CustAddInfoCommand
  ): Promise<AxiosResponse<CustAddInfoResponse>> =>
    api.post(`/api/sals/custs/add-info`, command),

  // 추가 정보 수정
  updateCustAddInfo: (
    custAddInfoId: number,
    command: CustAddInfoCommand
  ): Promise<AxiosResponse<CustAddInfoResponse>> =>
    api.put(`/api/sals/custs/add-info/${custAddInfoId}`, command),

  // 추가 정보 삭제
  deleteCustAddInfo: (custAddInfoId: number): Promise<AxiosResponse<void>> =>
    api.remove(`/api/sals/custs/add-info/${custAddInfoId}`),
}

export default custAddInfoService
