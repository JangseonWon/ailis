import {
  CustReqPossTstItemCommand,
  CustReqPossTstItemResponse,
  CustReqPossTstItemUpdateCommand,
} from '@/core/dto/customer/custReqPossTstItem.dto'
import { Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const custReqPossTstItemService = {
  // 의뢰가능검사 목록 조회 (페이지네이션)
  getCustReqPossTstItemList: (
    custMstId: string,
    params: PageParams
  ): Promise<AxiosResponse<Page<CustReqPossTstItemResponse>>> =>
    api.get(`/api/sals/custs/req-tst-item?custMstId=${custMstId}`, params),

  // 의뢰가능검사 단건 조회
  getCustReqPossTstItem: (
    custReqPossTstItemId: number
  ): Promise<AxiosResponse<CustReqPossTstItemResponse>> =>
    api.get(`/api/sals/custs/req-tst-item/${custReqPossTstItemId}`),

  // 의뢰가능검사 생성
  createCustReqPossTstItem: (
    command: CustReqPossTstItemCommand
  ): Promise<AxiosResponse<CustReqPossTstItemResponse>> =>
    api.post(`/api/sals/custs/req-tst-item`, command),

  // 의뢰가능검사 수정
  updateCustReqPossTstItem: (
    custReqPossTstItemId: number,
    command: CustReqPossTstItemUpdateCommand
  ): Promise<AxiosResponse<CustReqPossTstItemResponse>> =>
    api.put(`/api/sals/custs/req-tst-item/${custReqPossTstItemId}`, command),

  // 의뢰가능검사 삭제
  deleteCustReqPossTstItem: (
    custReqPossTstItemId: number
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/sals/custs/req-tst-item/${custReqPossTstItemId}`),

  // 의뢰가능여부(reqPossYn) 조회
  getReqPossYn: (
    custMstId: string
  ): Promise<AxiosResponse<{ reqPossYn: boolean }>> =>
    api.get(`/api/sals/custs/rst-if-method/possYn/${custMstId}`),

  // 의뢰가능여부(reqPossYn) 업데이트
  updateReqPossYn: (
    custMstId: string,
    reqPossYn: boolean
  ): Promise<AxiosResponse<{ reqPossYn: boolean }>> =>
    api.patch(`/api/sals/custs/rst-if-method/possYn/${custMstId}`, { reqPossYn }),
}

export default custReqPossTstItemService
