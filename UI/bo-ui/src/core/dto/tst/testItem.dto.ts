// --- Standard Charge ---

type StandardChargeResponse = {
  stndChargeId: string
  tstCd: string
  applyStartDt: string // LocalDate from backend
  applyEndDt: string // LocalDate from backend
  insuCd?: string | null
  insuCateNo?: string | null
  relatValuePoint?: number | null
  insurePrice: number
  qladCharge: number
  stndPrice: number
  lowestCharge: number
  qladCd?: string | null
  relatValueQladPoint: number
  outputInsuCd?: string | null
  totalQladCharge: number
  supval: number
  addtax: number
  creator: string
  createDtime: string // LocalDateTime from backend
}

export type { StandardChargeResponse }