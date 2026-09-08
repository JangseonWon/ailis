export interface LoginLogSearchParam {
  userNm?: string
  startDate?: string
  endDate?: string
}

export interface LoginLogResponse {
  loginLogId: number
  userId: string
  deptNm?: string
  userNm?: string
  accessIpAddr?: string
  macAddr?: string
  loginDtime?: string
  logoutDtime?: string
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
  position?: string
  loginCount: number
}
