export interface SalsActionResponse {
  salsActionId: number
  custMstId: string
  custCd: string
  visitDtime?: string
  visitPrpsCd?: string
  visitTargetPersonNm?: string
  visitTargetPersonContact?: string
  memo?: string
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface SalsActionCommand {
  custMstId: string
  custCd: string
  visitDtime?: string | null
  visitPrpsCd?: string
  visitTargetPersonNm?: string
  visitTargetPersonContact?: string
  memo?: string
  useYn: boolean
}

export interface SalsActionSearchParam {
  custMstId?: string
  visitPrpsCd?: string
}
