type CustResponse = {
  custMstId?: string
  custCd: string
  custNm: string
  rstOutputCustNm?: string
  rprsNm?: string
  rprsCustYn: boolean
  rprsCustCd?: string
  custDivCd: string
  directAcctCd?: string
  directAcctAcctCd?: string
  frgnAcctYn: boolean
  studyProjCustYn: boolean
  studyProjNm?: string
  natnCd: string
  useLangCd: string
  crcyCd: string
  custStatCd: string
  reqPossYn: boolean
  custTypeCd: string
  custGradeCd?: string
  branchCd?: string
  bzoffiCd?: string
  bzoffiPicId?: string
  asrtCd?: string
  zipcd?: string
  addr1?: string
  addr2?: string
  hpUrl?: string
  careInstNo?: string
  careInstId?: string
  bizrno?: string
  corpNo?: string
  bzse?: string
  bztp?: string
  biznm?: string
  bizregRprsNm?: string
  openDt?: string // LocalDate
  billPublYn: boolean
  billAutoPublTargetYn: boolean
  addtaxInclYn: boolean
  taxDivCd: string
  billPic?: string
  billPicEmaiAddr?: string
  billPicTelno?: string
  billPublDt?: number // Int
  rprsAcctBillCombPublYn: boolean
  payRtday?: number // Int
  payPlanDt?: number // Int
  payMethodCd?: string
  gccStmtMethodCd: string
  sapCustCd?: string
  spcmPickupMethodCd?: string
  gcgPickupPicEmpNo?: string
  truncUnitCd?: string
  invcEmailRecpYn: boolean
  invcRecpEmailAddr?: string
  outamtWritingYn: boolean
  sotOutputYn: boolean
  sotOutputQnty: number // Int
  rstNtcnRecpYn: boolean
  rstNtcnRecpEmailAddr?: string
  creator: string
  createDtime: string // LocalDateTime
  updater: string
  updateDtime: string // LocalDateTime
}

type CustListResponse = {
  custMstId: string
  custCd: string
  custNm: string
  bzoffiCd?: string
  deptNm?: string
  custDivCd?: string
  custTypeCd?: string
  rprsCustCd?: string
  rprsCustNm?: string
  bizrno?: string
  careInstNo?: string
  sapCustCd?: string
  salsPicInfo?: string // 영업담당자 팀:이름(사번 user 테이블 치환) ex  G:홍길동,C:김둘리,H:마이콜  / 해외거래처일경우 OBT:김해외
  custStatCd?: string
  createDtime?: string
}

type CustSearchParam = {
  bzoffiCd?: string
  custCdNm?: string
  custCd?: string
  rprsCustCdNm?: string
  rprsCustCd?: string
  custStatCd?: string
  regStartDt?: string
  regEndDt?: string
  empUserId?: string // bzoffiCd 처럼 base-service기 때문에 Id값만 받음
  custDivCd?: string
  asrtCd?: string
  medicalSubj?: string
  bizrno?: string
  careInstNo?: string
  cntrStartDt?: string
  cntrEndDt?: string
  cntrEndStartDt?: string
  cntrEndEndDt?: string
  recntrMonth?: string
  frgnAcctYn?: boolean | null
  studyProjCustYn?: boolean | null
  sapCustCd?: string
  custTypeCd?: string
}

type CustAutoCompleteSearchParam = {
  custCdNm?: string
  rprsCustCdNm?: string
}

type CustAutoCompleteResponse = {
  custCd?: string
  custNm?: string
  rprsCustCd?: string
  rprsCustNm?: string
}

type SalsPicInfoAutoCompleteSearchParam = {
  empUserIdNm?: string
}

type SalsPicInfoAutoCompleteResponse = {
  empUserId?: string
  empUserNm?: string
}

export type {
  CustResponse,
  CustListResponse,
  CustSearchParam,
  CustAutoCompleteSearchParam,
  CustAutoCompleteResponse,
  SalsPicInfoAutoCompleteSearchParam,
  SalsPicInfoAutoCompleteResponse,
}
