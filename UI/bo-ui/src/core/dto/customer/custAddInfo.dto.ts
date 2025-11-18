export interface CustAddInfoResponse {
  custAddInfoId: number
  custMstId: string
  custCd: string
  spnoteDivCd?: string // nullable
  spnote?: string // nullable
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface CustAddInfoCommand {
  custMstId: string
  custCd: string
  spnoteDivCd?: string // nullable
  spnote?: string // nullable
  useYn: boolean
}
