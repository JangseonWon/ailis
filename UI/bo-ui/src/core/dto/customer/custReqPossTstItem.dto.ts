export type CustReqPossTstItemResponse = {
  custReqPossTstItemId: number
  custMstId: string
  custCd: string
  tstCd: string
  creator: string
  createDtime: string
}

export type CustReqPossTstItemCommand = {
  custMstId: string
  custCd: string
  tstCd: string
}

export type CustReqPossTstItemUpdateCommand = {
  tstCd: string
}
