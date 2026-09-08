export interface TabTestChargeDtoRes {
  stndChargeId: string
  tstCd: string
  applyStartDt: Date
  applyEndDt: Date
  insuCd?: string
  insuCateNo?: string
  relatValuePoint?: number
  insurePrice: number
  qladCharge: number
  stndPrice: number
  lowestCharge: number
  qladCd?: string
  relatValueQladPoint: number
  outputInsuCd?: string
  totalQladCharge: number
  supval: number
  addtax: number
  creator: string
  createDtime: string
}

export interface TabTestChargeDtoReq {
  tstCd: string
  applyStartDt: Date
  applyEndDt: Date
  insuCd?: string
  insuCateNo?: string
  relatValuePoint?: number
  insurePrice: number
  qladCharge: number
  stndPrice: number
  lowestCharge: number
  qladCd?: string
  relatValueQladPoint: number
  outputInsuCd?: string
  totalQladCharge: number
  supval: number
  addtax: number
}
