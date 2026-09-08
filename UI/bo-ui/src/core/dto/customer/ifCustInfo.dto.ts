/**
 * 컬럼 매핑 정보
 */
export interface IfConfInfoCommand {
  ifConfInfoId?: string // 응답 시 포함됨
  ifFieldInfoId: string
  colIdx: number
}

/**
 * Excel 설정 등록/수정 Command DTO
 */
export interface IfCustInfoCommand {
  custMstId: string
  custCd: string
  applyStartDt: string
  applyEndDt?: string
  headerInclYn: boolean
  skipRowCnt?: number
  ifDesc?: string
  confInfoList: IfConfInfoCommand[]
}

/**
 * Excel 설정 응답 DTO
 */
export interface IfCustInfoResponse {
  ifCustInfoId?: string
  custMstId: string
  custCd: string
  custNm?: string
  applyStartDt: string
  applyEndDt?: string
  headerInclYn: boolean
  skipRowCnt?: number
  ifDesc?: string
  confInfoList: IfConfInfoCommand[]
  creator?: string
  createDtime?: string
  updater?: string
  updateDtime?: string
}

/**
 * Excel 설정 검색 파라미터
 */
export interface IfCustInfoSearchParam {
  custMstId?: string
}

/**
 * 고객별 엑셀 연동 설정 응답 (Inner API)
 */
export interface ExcelConfigResponse {
  headerInclYn: boolean
  skipRowCnt: number
}
