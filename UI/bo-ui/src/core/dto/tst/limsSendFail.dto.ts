export type NullFieldInfo = { field: string; label: string }

export type LimsSendFailSearchParam = {
  startReqDt?: string
  endReqDt?: string
  startSendDt?: string
  endSendDt?: string
  tstReqNo?: string
  tstCd?: string
  _rev?: number
}

export type LimsSendFailResponse = {
  limsFailId: string
  tstItemId: string
  tstReqDt: string
  tstReqNo: string
  tstCd: string
  sendJson: string | null
  errorResponse: string | null
  httpStatus: number | null
  nullFields: NullFieldInfo[] | null
  resolvedYn: boolean
  createDtime: string
}

export type LimsFailRetryCommand = {
  limsFailIds: string[]
  startReqDt?: string
  endReqDt?: string
}
