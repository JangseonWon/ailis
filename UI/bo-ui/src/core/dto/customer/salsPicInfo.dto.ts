export interface SalsPicInfoResponse {
  gcgnSalsPicInfoId: number
  custMstId: string
  applyStartDt: string
  salsTeamCd: string
  empUserId: string
  custCd: string
  applyEndDt?: string
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
  empUserNm?: string
}

export interface SalsPicInfoCommand {
  custMstId: string
  applyStartDt: string
  salsTeamCd: string
  empUserId: string
  empNm?: string
  custCd: string
  applyEndDt?: string | null
}

export interface SalsPicInfoSearchParam {
  custMstId?: string
  salsTeamCd?: string
  empUserId?: string
}
