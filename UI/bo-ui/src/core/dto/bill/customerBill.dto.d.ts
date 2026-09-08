export interface DemandSearchDto {
  clcdYn: string
  startDt: string
  endDt: string
  custCd?: string
  branchCd?: string
}

export interface DemandSearchFormDto {
  clcdYn: string
  startDt: string
  endDt: string
  custCd?: string
  branchCd?: string
}

export interface RequestSearchDto {
  custCd: string
  startDt: string
  endDt: string
  demandId?: string
  closingCd?: string
  tstReqDivCd?: string
  crcyCd?: string
  frgnAcctYn?: boolean
  includeCancelled?: boolean
  page?: number
  size?: number
}

export interface DemandRequest {
  custCd: string
  demandDt: string
  demandStartDt: string
  demandEndDt: string
  stndPrice: string
  supval: string
  addtax: string
  dscntRate: string
  exrtId?: string
  stndExrt?: string
  insurePrice?: string
  demandCharge?: string
  sapCustCd?: string
  invcRecpEmailAddr?: string
  demandMemo?: string
  frgnCrcyAmt?: string
  demandType?: string
  crcyCd?: string
}

export interface DemandResponse {
  demandId?: string
  custCd?: string
  custNm?: string
  branchNm?: string
  demandDt: string
  demandStartDt: string
  demandEndDt: string
  demandCreatorEmpNo?: string
  demandCreateDtime?: string
  stndPrice: number
  supval: number
  addtax: number
  demandCharge: number
  dscntRate?: number
  invcOutPutDtime?: string
  slstmtNo?: string
  slstmtSendDt?: string
  billPublYn: boolean
  invcRecpEmailAddr?: string
  bzoffiCd?: string
  sapCustCd?: string
  exrtId?: number
  creator: string
  createDtime: string
  colledgerId?: string
  demandMemo?: string
  createdRequestCount?: number
  crcyCd?: string
  crcyCdNm?: string
  frgnCrcyAmt?: number
  tstReqDivCd?: string
  demandType?: string
}

export interface RecalculateBillingRequest {
  startDt: string
  endDt: string
  bzoffiCd?: string
}

export interface RecalculateBillingResponse {
  insertedCount: number
  updatedCount: number
  deletedCount: number
}

export interface DemandRegisterResponse {
  demandId: string
  custCd: string
  demandDt: string
  demandCharge: number
  colledgerId: string
  createdRequestCount: number
}

export interface SendSalesStatementBatchResult {
  demandId: string
  sent: boolean
  slstmtNo?: string
  message: string
}

export interface SendSalesStatementBatchResponse {
  sentCount: number
  results: SendSalesStatementBatchResult[]
}

export interface SalesSlipProgress {
  current: number
  total: number
  done: boolean
  demandId?: string
  custNm?: string
  message?: string
  sentCount?: number
  failedCount?: number
  results?: SendSalesStatementBatchResult[]
}

export interface UpdateDemandMemoRequest {
  demandMemo?: string | null
}

export interface UpdateDemandMemoResponse {
  demandId: string
  demandMemo?: string | null
}

export interface UpdateRequestClosingMemoRequest {
  closingMemo?: string | null
}

export interface UpdateRequestClosingMemoResponse {
  tstItemId: string
  closingMemo?: string | null
}

export interface RequestResponse {
  tstItemId?: string
  tstReqDt: string
  tstReqNo: string
  tstReqDivCd: string
  custCd?: string
  custNm?: string
  patNm?: string
  hospChartNo?: string
  tstMediumCateCd?: string
  tstCd: string
  tstNm?: string
  stndPrice: string
  supval: number
  addTax: number
  demandCharge: number
  closingCd?: string
  closingSupval?: string
  closingAddtax?: string
  closingSpecialCharge?: string
  discountRate?: string
  crcyCd?: string
  exrtPrice?: string
  creator: string
  createDtime: string
  closingMemo?: string
}
