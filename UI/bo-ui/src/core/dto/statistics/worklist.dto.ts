export type WorklistItemSearchParam = {
  startDt?: string | null
  endDt?: string | null
  wrklistCd?: string | null
  tstCd?: string | null
  spcmCd?: string | null
}

export type WorklistItemResponse = {
  reqDt: string | null
  tstReqNo: number | null
  custCd: string | null
  custNm: string | null
  patNm: string | null
  patAge: number | null
  patGender: string | null
  patBday: string | null
  chartNo: string | null
  statNm: string | null
  tstCd: string | null
  tstNm: string | null
  deptNm: string | null
  mngGroup: string | null
  memo: string | null
  remark: string | null
  orderRegDtime: string | null
  limsApplyDtime: string | null
  subCustNm: string | null
  otherInstRegNo: string | null
  expectedDt: string | null
  agreeYn: boolean | null
  reqDocYn: boolean | null
  limsExpectedDt: string | null
}
