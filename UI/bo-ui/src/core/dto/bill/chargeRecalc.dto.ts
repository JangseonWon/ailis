export interface ChargeMismatchSearchParam {
  startDt: string
  endDt: string
  custCd?: string
}

export interface ChargeMismatchResponse {
  tstItemId: string
  tstReqDt: string
  tstReqNo: number
  tstCd: string
  tstNm: string
  custCd: string
  currentDemandCharge: number
  currentSupval: number
  currentAddtax: number
  newDemandCharge: number
  newSupval: number
  newAddtax: number
}

export interface ChargeRecalcCommand {
  items: ChargeRecalcItem[]
}

export interface ChargeRecalcItem {
  tstItemId: string
  demandCharge: number
  supval: number
  addtax: number
}
