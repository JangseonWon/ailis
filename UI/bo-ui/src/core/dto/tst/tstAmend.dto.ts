/**
 * 마감후수정 검색 파라미터
 */
export interface TstAmendSearchParam {
  startDt: string | null
  endDt: string | null
  amendStatCd: string | null
  custCd: string | null
  tstReqDtNo: string | null
}

/**
 * 마감후수정 목록 응답
 */
export interface TstAmendListResponse {
  amendId: string
  tstReqDt: string
  tstReqNo: number
  custCd: string
  custTstReqNo: string
  custTstCd: string
  amendStatCd: string
  rejectReasonCd: string | null
  itemDiffSummary: string | null
  confirmUser: string | null
  confirmDtime: string | null
  createDtime: string
}

/**
 * 마감후수정 상세 응답
 */
export interface TstAmendDetailResponse {
  amendId: string
  tstReqDt: string
  tstReqNo: number
  custCd: string
  custTstReqNo: string
  custTstCd: string
  amendStatCd: string
  rejectReasonCd: string | null
  diffSignature: string | null
  contentSignature: string | null
  patchPayload: string
  itemDiffSummary: string | null
  confirmUser: string | null
  confirmDtime: string | null
  confirmMemo: string | null
  createDtime: string
  updateDtime: string
}

/**
 * 승인/반려 커맨드
 */
export interface TstAmendConfirmCommand {
  memo?: string | null
}

export interface TstAmendRejectCommand {
  memo?: string | null
}
