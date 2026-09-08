import {
  AmtChangePageResponse,
  AmtChangeSearchParam,
} from '@/core/dto/tst/amtChange.dto'
import customerService from '@/core/services/customer/customer.service'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const amtChangeService = {
  /**
   * 수가변경 목록 조회
   */
  getAmtChangeList: (
    params: AmtChangeSearchParam
  ): Promise<AxiosResponse<AmtChangePageResponse>> =>
    api.get('/api/req/rbs/amt-change', params),

  /**
   * 시검/취소 상세 조회
   */
  getAmtChangeDetail: (
    amtChgId: string
  ): Promise<
    AxiosResponse<{
      amtChgId: string
      tstReqDt: string
      tstReqNo: number
      tstCd: string
      tstNm?: string | null
      beforeChangePrice?: number | null
      afterChangePrice?: number | null
      priceChangeCd?: string | null
      oldTstReqDt?: string | null
      oldTstReqNo?: number | null
      remark?: string | null
      beforeSupval?: number | null
      beforeAddtax?: number | null
      afterSupval?: number | null
      afterAddtax?: number | null
      lastApprStatCd?: string | null
      creator?: string | null
    }>
  > => api.get(`/api/req/rbs/amt-change/${amtChgId}`),

  /**
   * 시검/취소 신규 등록
   */
  registerAmtChange: (params: {
    tstReqDt: string
    tstReqNo: number
    tstCd: string
    beforeChangePrice?: number | null
    afterChangePrice?: number | null
    priceChangeCd?: string | null
    oldTstReqDt?: string | null
    oldTstReqNo?: number | null
    remark?: string | null
    beforeSupval?: number | null
    beforeAddtax?: number | null
    afterSupval?: number | null
    afterAddtax?: number | null
  }): Promise<AxiosResponse<string>> =>
    api.post('/api/req/rbs/amt-change', params),

  /**
   * 시검/취소 수정 (LAST_T 상태에서만 가능)
   */
  updateAmtChange: (
    amtChgId: string,
    params: {
      beforeChangePrice?: number | null
      afterChangePrice?: number | null
      priceChangeCd?: string | null
      oldTstReqDt?: string | null
      oldTstReqNo?: number | null
      remark?: string | null
      beforeSupval?: number | null
      beforeAddtax?: number | null
      afterSupval?: number | null
      afterAddtax?: number | null
    }
  ): Promise<AxiosResponse<void>> =>
    api.put(`/api/req/rbs/amt-change/${amtChgId}`, params),

  /**
   * 시검/취소 삭제
   */
  deleteAmtChange: (amtChgId: string): Promise<AxiosResponse<void>> =>
    api.remove(`/api/req/rbs/amt-change/${amtChgId}`),

  /**
   * 결재 요청 (LAST_T -> LAST_I)
   */
  requestApproval: (amtChgId: string): Promise<AxiosResponse<void>> =>
    api.post(`/api/req/rbs/amt-change/request-approval?amtChgId=${amtChgId}`),

  /**
   * 수가변경 승인
   */
  approveAmtChange: (params: {
    amtChgId: string
    apprMemo?: string
  }): Promise<AxiosResponse<void>> =>
    api.post('/api/req/rbs/amt-change/approve', params),

  /**
   * 직접거래처 자동완성 (customer.service 재사용)
   */
  getDirectCdNmAutoCompleteList:
    customerService.getDirectAcctCdNmAutoCompleteList,

  /**
   * 재수탁거래처 자동완성 (customer.service 재사용)
   */
  getCustCdNmAutoCompleteList: customerService.getCustCdNmAutoCompleteList,

  /**
   * 등록자 자동완성 (사용자 검색)
   */
  getCreatorAutoCompleteList: (params: {
    creatorIdNm: string
  }): Promise<AxiosResponse<any[]>> =>
    api.get('/api/base/users/autoComplete', params),

  /**
   * 수진자 자동완성
   */
  getPatientAutoCompleteList: (params: {
    patientNm: string
  }): Promise<AxiosResponse<any[]>> =>
    api.get('/api/req/rbs/patients/autoComplete', params),

  /**
   * 검사코드 자동완성
   */
  getTstCdAutoCompleteList: (params: {
    keyword: string
  }): Promise<AxiosResponse<{ tstCd: string; tstNm: string }[]>> =>
    api.get('/api/tst/bts/item/auto-complete', params),

  /**
   * 승인라인 조회
   * @param userId - 사용자 ID
   * @param apprDocTypeCd - 승인문서타입 (APDC_ET: 시검, APDC_CN: 취소)
   */
  getApprovalLine: (params: {
    userId: string
    apprDocTypeCd: string
  }): Promise<
    AxiosResponse<
      {
        apprSeq: number
        apprPersonEmpNo: string
        deptNm?: string
        userNm?: string
        jbpoNm?: string
      }[]
    >
  > => api.get('/api/req/rbs/amt-change/apprLine', params),
}

export default amtChangeService
