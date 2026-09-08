export interface ActionLogSearchParam {
  userNm?: string
  startDate?: string
  endDate?: string
  /** 화면 경로 부분일치. 화면에는 "화면명"으로 표시된다 (예: /system/UserActivityLog) */
  programPath?: string
}

export interface ActionLogResponse {
  /** ES 문서 ID ({partition}-{offset} 형태). RDB 시절 숫자 PK를 대신한다 */
  actionLogId: string
  createDtime?: string
  programPath?: string
  apiUrl?: string
  apiMethod?: string
  reqParam?: string
  accessIpAddr?: string
  userId?: string
  userNm?: string
  deptCd?: string
  deptNm?: string
}
