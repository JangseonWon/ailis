export interface ContractResponse {
  custCntrId: number
  custMstId: string
  custCd: string
  custNm?: string
  cntrNo?: string
  cntrDt?: string
  cntrStartDt?: string
  cntrEndDt?: string
  cntrType?: string
  recntrMonth?: string
  cntrNm?: string // Added back cntrNm
  cntrCont?: string
  cntrPicId?: string
  cntrPicNm?: string
  // atchGrupId: string; // Excluded as per user instruction
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface ContractCommand {
  custCd: string
  cntrNo?: string
  cntrDt?: string | null
  cntrStartDt?: string | null
  cntrEndDt?: string | null
  cntrType?: string
  recntrMonth?: string
  cntrNm?: string
  cntrCont?: string
  cntrPicId?: string
  atchGrupId: string
  useYn: boolean
}

export interface ContractSearchParam {
  custMstId: string
}
