import {
  TstAmendConfirmCommand,
  TstAmendDetailResponse,
  TstAmendListResponse,
  TstAmendRejectCommand,
  TstAmendSearchParam,
} from '@/core/dto/tst/tstAmend.dto'
import { Page } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const tstAmendService = {
  /**
   * 마감후수정 목록 조회
   */
  getList: (
    params: TstAmendSearchParam,
    headerParams?: Record<string, string>
  ): Promise<AxiosResponse<Page<TstAmendListResponse>>> =>
    api.get('/api/req/tst/amends', params, headerParams),

  /**
   * 마감후수정 상세 조회
   */
  getDetail: (
    amendId: string
  ): Promise<AxiosResponse<TstAmendDetailResponse>> =>
    api.get(`/api/req/tst/amends/${amendId}`),

  /**
   * 마감후수정 승인
   */
  confirm: (
    amendId: string,
    params?: TstAmendConfirmCommand
  ): Promise<AxiosResponse<void>> =>
    api.post(`/api/req/tst/amends/${amendId}/confirm`, params ?? {}),

  /**
   * 마감후수정 반려
   */
  reject: (
    amendId: string,
    params?: TstAmendRejectCommand
  ): Promise<AxiosResponse<void>> =>
    api.post(`/api/req/tst/amends/${amendId}/reject`, params ?? {}),
}

export default tstAmendService
