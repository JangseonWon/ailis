type LoginReqDto = {
  userId: string
  passwd: string
}

type AuthResult = {
  isSuccLogin: boolean
  reason: string
  msg: string
  timeLeftToken: number
  userId: string
  custCd: string
  custNm: string
  loginNm: string
  frgnAcctYn: boolean
  natnCd: string
  useLangCd: string
  crcyCd: string
  spcmPickupMethodCd: string
  reqPossTstLimitYn: boolean
  excelReqProcCd: string
}

type UserInfoDto = {
  userId: string
  userName: string
  authorities: string[]
}

export type { LoginReqDto, AuthResult, UserInfoDto }
