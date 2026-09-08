export interface RoleResponse {
  roleAuthMpgId?: number
  roleCd: string
  roleDivCd: string | null
  roleTypeCd: string
  authCdList: string[]
  creator?: string
  updater?: string
  createDtime?: string
  updateDtime?: string
}

export interface RoleRegisterCommand {
  roleAuthMpgId?: number
  roleCd: string
  roleDivCd: string | null
  roleTypeCd: string
  authCdList: string[]
}
