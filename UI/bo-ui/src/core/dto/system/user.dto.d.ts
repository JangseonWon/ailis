import { DepartmentDetailResponse } from '@/core/dto/system/department.dto'
import { SearchType } from '@/core/enums/system/user.enums'

type UserResponse = {
  userId: string
  userNm: string
  deptCd?: string
  dept?: DepartmentDetailResponse
  empNo?: string
  langTypeCd?: string
  natnCd?: string
  userEngNm?: string
  ofpoCd?: string
  jbpoCd?: string
  emailAddr?: string
  bzMoblPhno?: string
  moblPhno?: string
  offcTelNo?: string
  offcExtnTelNo?: string
  emplDivCd: string
  userStat: string
  lastLoginDtime?: Date
  ecnyDt: Date
  lcnyDt?: Date
  basicRoleCd: string
  addRoleLst?: string
  remark?: string
  loginPossYn: boolean
  useYn: boolean
}

type UserSearchParam = {
  q?: string
  userId?: string
  userNm?: string
  deptCd?: string
  deptNm?: string
  emailAddr?: string
  moblPhno?: string
  keyword?: string
  searchType?: SearchType
  useYn?: boolean
}

type UserUpdateCommand = {
  userNm: string
  deptCd?: string | null
  empNo?: string | null
  langTypeCd?: string | null
  natnCd?: string | null
  userEngNm?: string | null
  ofpoCd?: string | null
  jbpoCd?: string | null
  emailAddr?: string | null
  bzMoblPhno?: string | null
  moblPhno?: string | null
  offcTelNo?: string | null
  offcExtnTelNo?: string | null
  emplDivCd: string
  userStat: string
  pswd?: string | null
  ecnyDt: string
  lcnyDt?: string | null
  basicRoleCd: string
  addRoleLst?: string | null
  remark?: string | null
  loginPossYn: boolean
  useYn: boolean
}

type UserRegisterCommand = {
  userId: string
  userNm: string
  pswd?: string | null
  deptCd?: string | null
  empNo?: string | null
  langTypeCd?: string | null
  natnCd?: string | null
  userEngNm?: string | null
  ofpoCd?: string | null
  jbpoCd?: string | null
  emailAddr?: string | null
  bzMoblPhno?: string | null
  moblPhno?: string | null
  offcTelNo?: string | null
  offcExtnTelNo?: string | null
  emplDivCd: string
  userStat: string
  ecnyDt: string
  lcnyDt?: string | null
  basicRoleCd: string
  addRoleLst?: string | null
  remark?: string | null
}

export type {
  UserResponse,
  UserSearchParam,
  UserUpdateCommand,
  UserRegisterCommand,
}
