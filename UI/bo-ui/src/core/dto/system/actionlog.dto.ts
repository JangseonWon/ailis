export interface ActionLogSearchParam {
  userNm?: string
  startDate?: string
  endDate?: string
  scrnNm?: string
}

export interface ActionLogResponse {
  actionLogId: number
  menuId?: number
  programId?: number
  programPath?: string
  apiUrl: string
  apiMethod: string
  reqParam?: string
  accessIpAddr?: string
  accessMacAddr?: string
  evntCont?: string
  downFileNm?: string
  creator?: string
  createDtime?: string
  updater?: string
  updateDtime?: string
  deptCd?: string
  deptNm?: string
  userId: string
  userNm?: string
  scrnId?: string
  scrnNm?: string
}
