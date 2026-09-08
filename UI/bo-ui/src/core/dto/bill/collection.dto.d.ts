export interface cardSearchDto {
  startDt: string
  endDt: string
  payDivCd: string
  regYn: boolean
}

export interface bankSearchDto {
  startDt: string
  endDt: string
  regYn: boolean
}

export interface cardPaymentResponse {
  cardPayId: string
  regYn: boolean
  payDivCd: string
  shopId: string
  tradeNo: string
  cardBillNo: string
  cardCompCd: string
  cardCompNm: string
  cardNo?: string
  instlMonth: string
  payAmt: number
  payDt: string
  payTime: string
  cardApprNo: string
  outamt: number
}

export interface bankDepositResponse {
  bankDepositId: string
  accountDivCd?: string
  accountNo?: string
  accountYear?: string
  surecpSlstmtNo?: string
  depositDt: string
  depositAmt: number
  outamt?: number
  crcyCd?: string
  crcyNm?: string
  remark?: string
  regYn?: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface CollectionBillResponse {
  colbillId: string | ''
  custCd: string | ''
  frgnAcctYn?: boolean | false
  colbillDt: string | ''
  payMethodCd: string | ''
  payMethodNm?: string | ''
  payAmt: number | 0
  cardPayId: string | ''
  bankDepositId: string | ''
  cardCompCd: string | ''
  cardCompNm?: string | ''
  cardApprNo: string | ''
  cardNo: string | ''
  cardBillNo: string | ''
  instlMonth: string | ''
  accountYear: string | ''
  surecpSlstmtNo: string | ''
  salesSlstmtNo: string | ''
  advreceYn: boolean
  closingCd: string | ''
  colledgerId: string | ''
  sendYn: boolean | false
  sapCustCd: string | ''
  bzoffiCd: string | ''
  custNm: string | ''
  bizrno: string | ''
  accountNo: string | ''
  remark: string | ''
  tradeNo: string | ''
  payDivCd: string | ''
  crcyCd?: string | ''
  detailCnt?: number
}

export interface DeleteCollectionBillResponse {
  colbillId: string
  deleted: boolean
}

export interface SendCollectionResponse {
  sentCount: number
  results: SendCollectionResult[]
}

export interface SendCollectionResult {
  colbillId: string
  sent: boolean
  message: string
}

export interface CollectionSendProgress {
  current: number
  total: number
  done: boolean
  colbillId?: string
  custNm?: string
  message?: string
  sentCount?: number
  failedCount?: number
  results?: SendCollectionResult[]
}

export interface SplitCollectionResponse {
  cardPayId?: string | null
  bankDepositId?: string | null
  totalPayAmt: number
  splitCount: number
  colbills: CollectionBillResponse[]
}

export interface CollectionLedgerResponse {
  custCd: string
  custNm?: string | null
  bizrno?: string | null
  transactions: CollectionLedgerTransaction[]
  totalDemandAmt: number
  totalCollectionAmt: number
  arBalance: number
}

export interface CollectionLedgerTransaction {
  colledgerId: string
  custCd: string
  custNm?: string | null
  isRprs: boolean
  colbillDt: string
  division: string
  colbillItemNm: string
  colbillAmt: number
  demandAmt: number
  collectAmt: number
  balance: number
}

export interface CardPaymentResponse {
  cardPayId: string
  regYn: boolean
  payDivCd: string
  shopId: string
  tradeNo: string
  cardBillNo?: string | null
  cardCompCd?: string | null
  cardCompNm?: string | null
  cardNo?: string | null
  instlMonth?: string | null
  payAmt: number
  payDt: string
  payTime?: string | null
  cardApprNo?: string | null
}

export interface BankDepositResponse {
  bankDepositId: string
  regYn: boolean
  accountNo?: string | null
  accountYear?: string | null
  surecpSlstmtNo?: string | null
  depositDt: string
  depositAmt: number
  outamt?: number | null
  crcyCd?: string | null
  remark?: string | null
}

export interface CollectionListSearchParam {
  startDt: string
  endDt: string
  custCd: string
  bzoffiCd: string
  closingCd: string
}
// 검색
export interface CollectionSearchParam {
  startDt: string
  endDt: string
  custCd?: string | null
  sendYn?: boolean | null
}

export interface CollectionLedgerSearchParam {
  custCd: string
  startDt: string
  endDt: string
}

export interface CardPaymentSearchParam {
  startDt: string
  endDt: string
  payDivCd?: string | null
  regYn?: boolean | null
}

export interface BankDepositSearchParam {
  startDt: string
  endDt: string
  regYn?: boolean | null
}

//등록
export interface RegisterCollectionCommand {
  custCd: string
  colbillDt: string
  payMethodCd: string
  payAmt: number
  cardPayId?: string | null
  cardApprNo?: string | null
  cardNo?: string | null
  cardBillNo?: string | null
  instlMonth?: string | null
  bankDepositId?: string | null
  accountYear?: string | null
  surecpSlstmtNo?: string | null
  cardCompNm?: string | ''
  cardCompCd?: string | ''
  closingCd: string
  advreceYn: boolean
  remark?: string | null
  /** Optional per-customer split (수금 분배). Omit or empty = single-customer mode. */
  details?: CollectionDetailInfo[] | null
}

export interface UpdateCollectionCommand {
  colbillId: string
  custCd: string
  colbillDt: string
  payMethodCd: string
  payAmt: number
  cardPayId: string | null
  cardApprNo: string | null
  cardNo: string | null
  instlMonth: string | null
  cardBillNo: string | null
  bankDepositId: string | null
  accountYear: string | null
  surecpSlstmtNo: string | null
  cardCompNm?: string | ''
  advreceYn: boolean | false
  cardCompCd?: string | ''
  closingCd: string | ''
  remark: string | null
  /** Optional per-customer split (수금 분배). Omit or empty = single-customer mode. */
  details?: CollectionDetailInfo[] | null
}

export interface UpdateClosingRequest {
  closingCd: string
}

export interface RegisterSplitPaymentCommand {
  cardPayId?: string | null
  bankDepositId?: string | null
  splits: SplitPaymentInfo[]
}

export interface SplitPaymentInfo {
  custCd: string
  payAmt: number
  colbillDt: string
}

export interface SendCollectionToErpCommand {
  colbillIds: string[]
  stcd1?: string | null
  bankl?: string | null
  bankn?: string | null
}

/** Per-customer split detail line for colbill (수금 분배 상세) */
export interface CollectionDetailInfo {
  custCd: string
  payAmt: number
  remark?: string | null
}

/** Response: per-customer breakdown of a single colbill from sbl_colbill_detail */
export interface CollectionBillDetailResponse {
  colbillDetailId: string
  colbillId: string
  custCd: string
  custNm?: string | null
  payAmt: number
  remark?: string | null
  isRprs?: boolean
}
