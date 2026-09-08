export interface HospitalResponse {
  custMstId: string
  custCd: string
  custNm: string
  telNo?: string
  zipcd?: string
  addr1?: string
  addr2?: string
  createDtime: string
}

export interface HospitalCommand {
  custNm: string
  telNo?: string
  zipcd?: string
  addr1?: string
  addr2?: string
  custDivCd: string
  directAcctCd: string
  custTypeCd: string
  custStatCd: string
  reqPossYn: boolean
  rprsCustYn: boolean
  studyProjCustYn: boolean
  reqDivCd: string
  billPublYn: boolean
  addtaxInclYn: boolean
  rprsAcctBillCombPublYn: boolean
  gccStmtMethodCd: string
  spcmPickupMethodCd: string
  outamtWritingYn: boolean
  frgnAcctYn: boolean
  natnCd: string
  useLangCd: string
  crcyCd: string
}
