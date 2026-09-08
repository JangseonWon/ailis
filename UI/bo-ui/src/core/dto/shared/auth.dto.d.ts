type AdminLoginReqDto = {
  adminId: string
  passwd: string
}

type AuthResult = {
  isSuccLogin: boolean
  reason: string
  msg: string
  timeLeftToken: number
}

type AdminInfoDto = {
  adminId: string
  email: string
  adminName: string
  deptCd: string
  deptNm: string
  roleCodes: string[]
  authorities: string[]
}

export { AdminLoginReqDto, AuthResult, AdminInfoDto }
