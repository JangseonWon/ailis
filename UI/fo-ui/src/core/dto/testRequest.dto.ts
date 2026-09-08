export type TestRequestSearchParam = {
  directAcctCd?: string
  startTstReqNo?: number | null
  endTstReqNo?: number | null
  startTstReqDt?: string
  endTstReqDt?: string
  patNm?: string
  tstReqStatCd?: string
}

export type TestRequestPatientResponse = {
  patientId: string
  tstReqDt: string
  tstReqNo: string
  patNm: string
  custCd: string
  custNm: string
  patBday: string
  hospChartNo: string
  tstReqStatCd: string
  directAcctCd: string
  directAcctNm: string
}

export interface TstItemSaveCommand {
  tstCd: string
  spcmCd?: string
  awbCom?: string
  awbNo?: string
  tstReqStatCd?: string
}

export interface RefItemSaveCommand {
  refCd: string
  refCont: string
}

export interface TstRequestSaveCommand {
  custCd: string
  tstReqDt: string
  tstReqDivCd: string
  patNm: string
  reportLanCd: string
  patRrn1?: string
  patGenderCd?: string
  patBday?: string
  patAge?: number
  hospChartNo?: string
  memo?: string
  mediSbjtNm?: string
  drNm?: string
  sikRoom?: string
  spcmTakeDt?: string
  spcmCnt?: number
  remark?: string
  tstReqStatCd?: string
  tstItems?: TstItemSaveCommand[]
  refItems?: RefItemSaveCommand[]
}

export interface TstRequestUpdateCommand {
  tstReqDivCd: string
  patNm: string
  reportLanCd: string
  patGenderCd?: string
  patBday?: string
  patAge?: number
  hospChartNo?: string
  mediSbjtNm?: string
  drNm?: string
  sikRoom?: string
  spcmTakeDt?: string
  spcmCnt?: number
  tstReqStatCd?: string
  remark?: string
  tstItems?: TstItemSaveCommand[]
  refItems?: RefItemSaveCommand[]
}

export interface TstItemConfirmCommand {
  tstItemId: string
  tstCd: string
  spcmCd?: string
  awbCom?: string
  awbNo?: string
}

export interface TstRequestConfirmCommand {
  tstItems?: TstItemConfirmCommand[]
}

export interface TstRequestSaveResponse {
  patientId: string
  tstReqDt: string
  tstReqNo: number
}

export type TstItemDetailResponse = {
  tstItemId: string
  tstCd: string
  tstNm: string
  spcmCd: string
  spcmNm: string
  awbCom?: string
  awbNo?: string
  creator: string
  createDtime: string
}

export type TstItemListResponse = {
  tstItemId: string
  patientId: string
  tstReqDt: string
  tstReqNo: string
  tstCd: string
  tstNm: string
  spcmCd?: string
  spcmNm?: string
  awbCom?: string
  awbNo?: string
  patNm?: string
  patBday?: string
  tstReqStatCd?: string
  directAcctCd?: string
  custCd?: string
}

export type TstItemSearchParam = {
  startTstReqDt?: string
  endTstReqDt?: string
  patNm?: string
  tstReqStatCd?: string
  tstReqStatCds?: string[]
  page?: number
  size?: number
}

export type TstItemSummaryResponse = {
  total: number
  pendingApproval: number
  approval: number
  inProgress: number
  completed: number
}

export type RefItemDetailResponse = {
  refCd: string
  refNm: string
  refEngNm: string | null
  refCont: string
  estlYn: boolean
}

export interface LimsSendFieldInfo {
  fieldCd: string
  fieldNm: string
  sourceColumn: string | null
  requiredYn: boolean
}

export interface LimsSendRuleInfo {
  tstCd: string
  useYn: boolean
  requiredFields: LimsSendFieldInfo[]
}

export type TstRequestDetailResponse = {
  patientId: string
  tstReqDt: string
  tstReqNo: string
  custNm: string
  tstReqDivCd: string
  patNm: string
  patBday?: string
  patAge?: number
  patGenderCd?: string
  hospChartNo?: string
  mediSbjtNm?: string
  drNm?: string
  sikRoom?: string
  spcmTakeDt?: string
  spcmCnt?: number
  tstReqStatCd?: string
  reportLanCd?: string
  remark?: string
  tstItems: TstItemDetailResponse[]
  refItems: RefItemDetailResponse[]
}
