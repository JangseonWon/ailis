export type ChargeChangeApprovalSearchParam = {
  startDt?: string | null
  endDt?: string | null
  tstCd?: string | null
  custCd?: string | null
  changeKindCd?: string | null
}

export type ChargeChangeApprovalResponse = {
  tstReqDt: string | null
  tstReqNo: number | null
  tstCd: string | null
  changeKindNm: string | null
  memo: string | null
}
