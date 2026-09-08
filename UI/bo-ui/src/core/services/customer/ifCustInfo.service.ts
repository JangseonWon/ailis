import {
  IfCustInfoCommand,
  IfCustInfoResponse,
} from '@/core/dto/customer/ifCustInfo.dto'
import { Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const ifCustInfoService = {
  /**
   * 고객 Excel 설정 목록 조회 (페이징)
   */
  getIfCustInfoList: (
    params: PageParams & { custMstId?: string }
  ): Promise<AxiosResponse<Page<IfCustInfoResponse>>> =>
    api.get('/api/sals/custs/excel-configs', params),

  /**
   * 고객 Excel 설정 상세 조회
   */
  getIfCustInfoDetail: (
    ifCustInfoId: string
  ): Promise<AxiosResponse<IfCustInfoResponse>> =>
    api.get(`/api/sals/custs/excel-configs/${ifCustInfoId}`),

  /**
   * 고객 Excel 설정 등록
   */
  createIfCustInfo: (
    command: IfCustInfoCommand
  ): Promise<AxiosResponse<IfCustInfoResponse>> =>
    api.post('/api/sals/custs/excel-configs', command),

  /**
   * 고객 Excel 설정 수정
   */
  updateIfCustInfo: (
    ifCustInfoId: string,
    command: IfCustInfoCommand
  ): Promise<AxiosResponse<IfCustInfoResponse>> =>
    api.put(`/api/sals/custs/excel-configs/${ifCustInfoId}`, command),

  /**
   * 고객 Excel 설정 삭제
   */
  deleteIfCustInfo: (ifCustInfoId: string): Promise<AxiosResponse<void>> =>
    api.remove(`/api/sals/custs/excel-configs/${ifCustInfoId}`),
}

export default ifCustInfoService
