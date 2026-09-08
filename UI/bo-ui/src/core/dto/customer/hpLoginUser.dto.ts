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

export interface HpLoginUserUpdateCommand {
  hpLoginUserId: string
  custMstId: string
  custCd: string
  hpCustDiv?: string
  loginId: string
  loginPswd?: string // optional: 입력 시에만 변경
  loginNm?: string
  loginPersonContact?: string
  useYn: boolean
}
