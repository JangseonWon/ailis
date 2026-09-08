export interface SmsLogSearchParam {
  patNm?: string
  custNm?: string
  smsMsg?: string
  sendSuccYn?: boolean
  startDate?: string
  endDate?: string
}

export interface SmsLogResponse {
  smLogId: string
  smsSendNo: string
  smsRecvNo: string
  smsMsg?: string
  tstReqDt?: string
  tstReqNo?: number
  patNm?: string
  custCd?: string
  custNm?: string
  sendSuccYn: boolean
  errMsg?: string
  atchFileGrupId?: string
  creator?: string
  creatorNm?: string
  createDtime: string
}
