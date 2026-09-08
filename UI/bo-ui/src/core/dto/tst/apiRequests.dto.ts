type ApiRequestsResponse = {
  apiReqStgId: string
  directAcctCd: string
  custCd: string
  custNm: string
  bizrno?: string | null
  careInstNo?: string | null
  tstReqDt: string            // YYYY-MM-DD
  tstReqNo: number
  custTstReqNo: string
  custTstReqNoShort?: string | null
  patNm: string
  hospChartNo?: string | null
  mediSbjtNm?: string | null
  sikRoom?: string | null
  drNm?: string | null
  memo?: string | null
  patGenderCd?: string | null
  patAge?: number | null
  patBday?: string | null     // YYYY-MM-DD
  tstCd: string
  custTstCd: string
  spcmCd: string
  spcmTakeDt?: string | null      // ISO datetime
  registDtime?: string | null // ISO datetime
  rgstCd: string,
  rgstNm?: string | null,
  patGenderNm?: string | null,
  rawRequest?: any | null
}

type ApiRequestSearchParam = {
  startTstReqDt?: string | null
  endTstReqDt?: string | null
  custCdNm?: string
  custCd?: string
  directAcctCd?: string
  isRegistered?: boolean
  rgstCd?: string | null
}

export type {
  ApiRequestsResponse,
  ApiRequestSearchParam
}