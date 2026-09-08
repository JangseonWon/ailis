/**
 * 고객 수가 API 응답 타입
 */
export type ChargeResponse = {
  custChargeId: string
  custMstId?: string
  custCd: string
  custNm: string
  applyStartDt: string
  applyEndDt: string
  tstCd: string
  tstNm: string
  crcyCd: string
  stndPrice?: number
  specialCharge: number
  supval?: number
  addtax?: number
  remark?: string
  apprInfoId?: string
  currApprSeq?: number
  apprSubmsEmpNo?: string
  apprSubmsDtime?: string
  lastApprStatCd: string
  apprLvlCd?: string
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}
export type ChargeApproveRequestCommand = {
  custChargeId: string
}
export type ChargeApproveActionCommand = {
  custChargeId: string
  apprMemo?: string
}
/**
 * 고객 수가 등록용 Command 타입
 */
export type ChargeCommand = {
  custMstId: string
  custCd: string
  applyStartDt: string
  applyEndDt?: string | null
  tstCd: string
  crcyCd: string
  stndPrice?: number | null
  specialCharge: number
  supval?: number | null
  addtax?: number | null
  remark?: string | null
  lastApprStatCd: string
}

/**
 * 고객 수가 수정용 Command 타입
 */
export type ChargeUpdateCommand = {
  applyStartDt: string
  applyEndDt: string
  crcyCd: string
  specialCharge: number
  supval?: number | null
  addtax?: number | null
  remark?: string | null
}

/**
 * 고객 수가 검색 파라미터 타입
 */
export type ChargeSearchParam = {
  custMstId?: string
  bzoffiCd?: string
  custCd?: string
  custNm?: string
  custCdNm?: string
  tstCd?: string
  lastApprStatCd?: string
  includeHistory?: boolean
  searchDate?: string | null
  refDt?: string | null
  useYn?: boolean
  dateSearchType?: 'start' | 'end'
  startDt?: string | null
  endDt?: string | null
  empUserId?: string
  empUserNm?: string // 담당사원 이름 필드 추가
  empUserIdNm?: string // 담당사원 통합 검색용 필드 추가
  myApproval?: boolean // 내 결재 필터 (true: 내가 결재라인에 포함된 건만)
  isExcel?: boolean // 엑셀 다운로드 요청 여부
  _t?: number // 캐시 무효화를 위한 타임스탬프
}

/**
 * 검사코드 자동완성 검색 파라미터 타입
 */
export type TstCdAutoCompleteSearchParam = {
  keyword?: string
}

/**
 * 검사코드 자동완성 응답 타입
 */
export type TstCdAutoCompleteResponse = {
  tstCd: string
  tstNm: string
}

/**
 * 엑셀 일괄 등록 검증 응답 타입
 */
export type ExcelRegisterValidationResponse = {
  isValid: boolean
  totalCount: number
  validCount: number
  invalidCount: number
  errors: ValidationError[]
}

/**
 * 검증 오류 상세 타입
 */
export type ValidationError = {
  rowNumber: number
  custCd: string | null
  tstCd: string | null
  fieldName: string
  errorCode: string
  errorMessage: string
}

// Define ApprovalLineInfo type first, based on backend ApprInfoResponse.kt
export type ApprovalLineInfo = {
  apprInfoId?: string
  apprInfoNo?: number
  apprSeq: number
  apprDocTypeCd?: string
  apprPersonEmpNo: string
  apprPersonNm?: string
  deptNm?: string
  jbpoNm?: string
  apprStatCd: string
  apprStatNm?: string
  apprCmplDtime?: string
  apprMemo?: string
}

// Define ChargeApproveResponse type, based on backend ChargeApproveResponse.kt
export type ChargeApproveResponse = {
  crcyCd?: string
  custChargeId: string
  custCd: string
  custNm: string
  tstCd: string
  tstNm?: string // Assuming tstNm is optional based on mapping
  applyStartDt: string // LocalDate from backend
  applyEndDt: string // LocalDate from backend
  specialCharge: number // Long from backend
  stndPrice?: number // Long? from backend
  lowestCharge?: number // Long? from backend
  supval?: number // Long? from backend
  addtax?: number // Long? from backend
  remark?: string
  apprInfoNo?: number // Long? from backend
  currApprSeq?: number
  apprSubmsEmpNo?: string
  apprSubmsDtime?: string // LocalDateTime from backend
  lastApprStatCd: string
  apprLvlCd?: string
  apprLvlNm?: string
  approvalLines?: ApprovalLineInfo[]
  canApproveThisItem?: boolean // New field for frontend to enable/disable button
}
