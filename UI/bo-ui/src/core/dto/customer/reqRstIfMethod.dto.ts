export interface ReqRstIfMethodResponse {
  reqRstIfMethodId: string
  custMstId: string
  applyStartDt: string
  custCd: string
  applyEndDt: string | null
  reqMethodCd: string // 'RQIF' | 'RITP'
  reqIfTypeCd: string | null
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface ReqRstIfMethodCommand {
  custMstId: string
  custCd: string
  reqMethodCd: string // 'RQIF' | 'RITP'
  reqIfTypeCd?: string | null
}
