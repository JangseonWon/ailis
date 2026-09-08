import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

/**
 * 고객 검사코드 매핑 응답 DTO
 */
export interface CustTstCdMpgResponse {
  custCd: string
  custTstCd: string
  custSubTstCd?: string | null
  tstCd: string
  tstNm: string
  spcmCd?: string | null // 대표검체 (nullable)
}

/**
 * 고객 검사코드 조회 파라미터
 */
export interface CustTstCdMpgSearchParam {
  custCd: string
  custTstCd: string
  custSubTstCd?: string
}

const custTstCdMpgService = {
  /**
   * 고객 검사코드 조회 (고객코드 + 검사코드 → 내부 검사코드 + 대표검체)
   * GET /api/sals/cust-tst-cd-mpg
   */
  getCustTstCdMapping: (
    params: CustTstCdMpgSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustTstCdMpgResponse>> =>
    api.get('/api/sals/cust-tst-cd-mpg', params, headerParams),

  /**
   * 고객별 검사코드 매핑 목록 조회
   * GET /api/sals/cust-tst-cd-mpg/list
   */
  getCustTstCdMappingList: (
    params: { custCd: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<CustTstCdMpgResponse[]>> =>
    api.get('/api/sals/cust-tst-cd-mpg/list', params, headerParams),
}

export default custTstCdMpgService
