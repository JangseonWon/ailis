export interface HpLoginUserResponse {
  hpLoginUserId: string
  custMstId: string
  custCd: string
  hpCustDiv?: string // nullable
  loginId: string
  loginPswd: string
  loginFailNum?: number // nullable
  pswdChngDtime?: string // nullable
  lastLoginDtime?: string // nullable
  loginNm?: string // nullable
  loginPersonContact?: string // nullable
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface HpLoginUserCommand {
  hpLoginUserId: string
  custMstId: string
  custCd: string
  hpCustDiv?: string // nullable
  loginId: string
  loginPswd: string
  loginFailNum?: number // nullable
  pswdChngDtime?: string // nullable
  lastLoginDtime?: string // nullable
  loginNm?: string // nullable
  loginPersonContact?: string // nullable
  useYn: boolean
}
