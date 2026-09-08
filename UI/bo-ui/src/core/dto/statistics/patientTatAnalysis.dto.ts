export type PatientTatAnalysisSearchParam = {
  startDt: string
  endDt: string
  tstCd?: string | null
}

export type PatientTatAnalysisResponse = {
  reqDt: string | null
  tstReqNo: number | null
  custCd: string | null
  custNm: string | null
  patNm: string | null
  patAge: number | null
  patGender: string | null
  pathNo: string | null
  partNm: string | null
  tstCd: string | null
  tstNm: string | null
  outsourceYn: boolean | null
  tstReqDtime: string | null
  tstStartDtime: string | null
  tstEndDtime: string | null
  expectedDt: string | null
  tatDay: number | null
  tatHour: number | null
  exceedDay: number | null
  exceedHour: number | null
  memo: string | null
  limsExpectedDt: string | null
}
