export interface HpLoginUserResponse {
  hpLoginUserId: string
  custMstId: string
  custCd: string
  hpCustDiv?: string
  loginId: string
  loginPswd: string
  loginFailNum?: number
  pswdChngDtime?: string
  lastLoginDtime?: string
  loginNm?: string
  loginPersonContact?: string
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export interface HpLoginUserCommand {
  hpCustDiv?: string
  loginId: string
  loginPswd: string
  loginNm?: string
  loginPersonContact?: string
  useYn: boolean
}
