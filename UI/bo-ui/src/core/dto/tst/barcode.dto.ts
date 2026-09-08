export type BarcodePatientRequest = {
  tstReqDt: string
  tstReqNo: number
  copies: number
}

export type BarcodeRequest = {
  patients: BarcodePatientRequest[]
  xOffset: number
  yOffset: number
}

export type DailyBarcodeRequest = {
  tstReqDt: string
  startTstReqNo?: number | null
  endTstReqNo?: number | null
  xOffset: number
  yOffset: number
  offset?: number
  limit?: number
}

export type BarcodeCountResponse = {
  count: number
}

export type BarcodeResponse = {
  payload: string // base64 encoded ZPL
}
