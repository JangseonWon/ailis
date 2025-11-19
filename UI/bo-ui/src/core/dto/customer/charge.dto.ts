export interface ChargeResponse {
  custChargeId: string
  custMstId?: string
  custCd: string
  applyStartDt: string
  applyEndDt: string
  tstCd: string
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
  custNm?: string
  bzoffiCd?: string
  bzoffiNm?: string
}

export interface ChargeCommand {
  custMstId?: string
  custCd: string
  applyStartDt: string
  applyEndDt: string
  tstCd: string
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
}

export interface ChargeSearchParam {
  bzoffiCd?: string
  lastApprStatCd?: string
}
