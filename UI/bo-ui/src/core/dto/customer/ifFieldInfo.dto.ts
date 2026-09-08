/**
 * 연동 필드 정보 응답 DTO
 */
export interface IfFieldInfoResponse {
  ifFieldInfoId: string
  ifFieldNm: string
  ifFieldColNm?: string
  ifFieldDesc?: string
  colType?: string // CT_DIRECT, CT_REF, CT_TST
  targetPath?: string // patNm, refItems[].refCd:refCont 등
  statDtlCd?: string // TA0001 등 (CT_REF용)
  ifFieldExps?: string // M→GD_M,F→GD_FM 등 (값 변환식)
  colIdx?: number // col_idx (scs_if_conf_info에서 조인)
}

/**
 * 연동 필드 자동완성 응답 DTO
 */
export interface IfFieldInfoAutoCompleteResponse {
  ifFieldInfoId: string
  ifFieldNm: string
}
