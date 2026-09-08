export interface CustContactResponse {
  custContactId: number
  custMstId: string
  custCd: string
  acctChargeNm?: string
  ofpoJbpo?: string
  telno?: string
  phno?: string
  email?: string
  remark?: string
  smsRecvYn?: boolean
  useYn: boolean
  creator: string
  empNm?: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface CustContactCommand {
  custMstId: string
  custCd: string
  acctChargeNm?: string
  ofpoJbpo?: string
  telno?: string
  phno?: string
  email?: string
  remark?: string
  smsRecvYn?: boolean
  useYn: boolean
}

export interface CustContactSearchParam {
  custMstId?: string
  acctChargeNm?: string
}
