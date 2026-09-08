import {
  ApprovalLineInfo,
  ChargeApproveActionCommand,
  ChargeApproveRequestCommand,
  ChargeApproveResponse,
  ChargeCommand,
  ChargeResponse,
  ChargeSearchParam,
  ChargeUpdateCommand,
  ExcelRegisterValidationResponse,
  TstCdAutoCompleteResponse,
  TstCdAutoCompleteSearchParam,
} from '@/core/dto/customer/charge.dto'
import {
  CustAutoCompleteSearchParam,
  CustCdNmAutoCompleteResponse,
  SalsPicInfoAutoCompleteResponse,
  SalsPicInfoAutoCompleteSearchParam,
} from '@/core/dto/customer/customer.dto'
import { Page, PageParams } from '@/core/dto/shared/shared.dto'
import { StandardChargeResponse } from '@/core/dto/tst/testItem.dto'
import { api } from '@/hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const chargeService = {
  /**
   * 고객 수가 목록을 조회합니다.
   */
  getCharges: (
    params: ChargeSearchParam & { isExcel?: boolean }
  ): Promise<AxiosResponse<Page<ChargeResponse>>> => {
    return api.get('/api/sals/custs/charges/list', params)
  },

  /**
   * 고객 수가 목록을 페이징하여 조회합니다.
   */
  getChargePage: (
    params: ChargeSearchParam & PageParams & { isExcel?: boolean }
  ): Promise<AxiosResponse<Page<ChargeResponse>>> => {
    return api.get('/api/sals/custs/charges', params)
  },

  /**
   * 고객수가 승인 목록을 페이징하여 조회합니다. (승인 페이지 전용)
   */
  getChargeApprovePage: (
    params: ChargeSearchParam & PageParams
  ): Promise<AxiosResponse<Page<ChargeApproveResponse>>> => {
    return api.get('/api/sals/custs/charges/approval', params)
  },

  /**
   * 고객코드/명 자동완성 목록을 조회합니다.
   */
  getCustCdNmAutoCompleteList: (
    params: CustAutoCompleteSearchParam
  ): Promise<AxiosResponse<CustCdNmAutoCompleteResponse[]>> => {
    return api.get('/api/sals/custs/autoComplete/custCdNm', params)
  },

  /**
   * 담당사원 자동완성 목록을 조회합니다.
   */
  getSalsPicAutoCompleteList: (
    params: SalsPicInfoAutoCompleteSearchParam
  ): Promise<AxiosResponse<SalsPicInfoAutoCompleteResponse[]>> => {
    return api.get('/api/sals/custs/sals-pics/autoComplete', params)
  },

  /**
   * 검사코드 자동완성 목록을 조회합니다.
   */
  getTstCdAutoCompleteList: (
    params: TstCdAutoCompleteSearchParam
  ): Promise<AxiosResponse<TstCdAutoCompleteResponse[]>> => {
    return api.get('/api/tst/bts/item/auto-complete', params)
  },

  /**
   * 검사코드 목록을 조회합니다. (SelectBox용 - 경량화된 응답)
   */
  getTstCdSimpleList: (params?: {
    useYn?: boolean
    tstLargeCateCd?: string
    tstMediumCateCd?: string
    tstCd?: string
    tstNm?: string
  }): Promise<AxiosResponse<TstCdAutoCompleteResponse[]>> => {
    return api.get('/api/req/rbs/bts-item/simple', { useYn: true, ...params })
  },

  /**
   * 검사종목 기준수가 목록을 조회합니다.
   */
  getStandardCharges: (
    tstCd: string
  ): Promise<AxiosResponse<StandardChargeResponse[]>> => {
    return api.get('/api/tst/bts/item/stnd-charge', {
      tstCd,
      sort: 'apply_start_dt:DESC',
    })
  },

  /**
   * 신규 고객 수가를 등록합니다.
   */
  registerCharge: (
    command: ChargeCommand
  ): Promise<AxiosResponse<ChargeResponse>> => {
    return api.post('/api/sals/custs/charges', command)
  },

  /**
   * 고객 수가 단건 정보를 조회합니다.
   */
  getCharge: (custChargeId: string): Promise<AxiosResponse<ChargeResponse>> => {
    return api.get(`/api/sals/custs/charges/${custChargeId}`)
  },

  /**
   * 고객 수가 정보를 수정합니다.
   */
  updateCharge: (
    custChargeId: string,
    command: ChargeUpdateCommand
  ): Promise<AxiosResponse<ChargeResponse>> => {
    return api.put(`/api/sals/custs/charges/${custChargeId}`, command)
  },

  /**
   * 고객 수가 정보를 삭제합니다.
   */
  removeCharge: (custChargeId: string): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/sals/custs/charges/${custChargeId}`)
  },

  /**
   * 고객 수가 승인 요청
   */
  requestApproval: (
    command: ChargeApproveRequestCommand
  ): Promise<AxiosResponse<ChargeResponse>> => {
    return api.post('/api/sals/custs/charges/approval/request', command)
  },

  /**
   * 고객 수가 승인 처리
   */
  approveCharge: (
    command: ChargeApproveActionCommand
  ): Promise<AxiosResponse<ChargeResponse>> => {
    return api.post('/api/sals/custs/charges/approval/approve', command)
  },

  /**
   * 고객 수가 승인 상세 조회 (결재선 포함)
   */
  getApprovalDetail: (custChargeId: string): Promise<AxiosResponse<any>> => {
    return api.get(`/api/sals/custs/charges/approval/${custChargeId}`)
  },

  /**
   * 고객 수가 반려 (결재중인 건만)
   */
  rejectCharge: (custChargeId: string): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/sals/custs/charges/approval/reject/${custChargeId}`)
  },

  /**
   * 고객 수가 목록을 엑셀로 다운로드합니다.
   */
  getChargeExcel: (params: ChargeSearchParam): Promise<AxiosResponse<Blob>> => {
    return api.get('/api/sals/custs/charges/excel', params, undefined, {
      responseType: 'blob',
    })
  },

  /**
   * 결재정보번호로 승인이력(결재라인)을 조회합니다.
   */
  getApprovalLines: (
    apprInfoNo: number
  ): Promise<AxiosResponse<ApprovalLineInfo[]>> => {
    return api.get(`/api/sals/custs/charges/approval/${apprInfoNo}/lines`)
  },

  /**
   * 영업소 목록을 조회합니다.
   */
  getSalesOffices: (): Promise<AxiosResponse<any[]>> =>
    api.get(`/api/base/departments/search?deptTypeCd=DT_SO`),

  /**
   * 고객 수가 엑셀 일괄 등록 사전 검증
   */
  validateExcelCharges: (
    commands: ChargeCommand[]
  ): Promise<AxiosResponse<ExcelRegisterValidationResponse>> => {
    return api.post('/api/sals/custs/charges/excel-valid', commands)
  },

  /**
   * 고객 수가 엑셀 일괄 등록
   */
  excelRegisterCharges: (
    commands: ChargeCommand[]
  ): Promise<AxiosResponse<ChargeResponse[]>> => {
    return api.post('/api/sals/custs/charges/excel-save', commands)
  },

  /**
   * 수가 불일치 의뢰 건수 조회
   */
  getChargeMismatchCount: (params: {
    custCd: string
    tstCd: string
    startDt: string
    endDt: string
    currentCharge: number
  }): Promise<AxiosResponse<number>> => {
    return api.get('/api/req/rbs/tst-items/charge-mismatch-count', params)
  },
}

export default chargeService
