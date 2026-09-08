type CustResponse = {
  // 기본정보
  custMstId?: string // 고객마스터 UUID
  custCd: string // 고객코드
  custNm: string // 고객명
  custDivCd: string // 고객구분코드      직접거래처여부 : 직접거래처 / 재수탁거래처
  directAcctCd?: string // 직접거래처코드
  directAcctNm?: string // 직접거래처코드의 custNm
  directAcctAcctCd?: string // 직접거래처거래처코드 인터페이스용
  rprsNm?: string // 대표자명
  rstOutputCustNm?: string // 결과지출력고객명
  careInstId?: string // 요양기관ID  ->  심평원명    scs_hosp_mst
  custTypeCd: string // 고객유형코드
  bzoffiCd?: string // 영업소코드
  bzoffiPicId?: string // 영업소담당자ID
  custStatCd: string // 고객상태코드
  rprsCustYn: boolean // 대표고객여부
  rprsCustCd?: string // 대표고객코드
  rprsCustNm?: string //  대표고객코드의 custNm
  studyProjCustYn: boolean // 연구과제고객여부
  studyProjNm?: string // 연구과제명
  asrtCd?: string // 종별코드
  careInstNo?: string // 요양기관번호
  careInstNm?: string // 요양기관번호의 careInstNm
  telNo?: string // 전화번호
  faxNo?: string // 팩스번호
  zipcd?: string // 우편번호
  addr1?: string // 주소1
  addr2?: string // 주소2
  reqDivCd: string // 의뢰구분코드 (공통코드 RQDV)
  // 사업자등록정보
  bizrno?: string // 사업자번호
  sapCustCd?: string // SAP고객코드
  corpNo?: string // 법인번호
  biznm?: string // 사업자명
  bztp?: string // 업종
  bzse?: string // 업태
  bizregRprsNm?: string // 사업자등록대표자명
  openDt?: string // LocalDate              // 개업일
  // 수금/정산/계산서정보
  billPublYn: boolean // 계산서발행여부
  addtaxInclYn: boolean // 부가세포함여부
  billPic?: string // 계산서담당자
  billPicEmaiAddr?: string // 계산서담당자이메일주소
  billPicTelno?: string // 계산서담당자전화번호
  billPublDt?: number // Int                // 계산서발행일자
  payRtday?: number // Int                  // 결제회전일
  payPlanDt?: number // Int                 // 결제예정일
  payMethodCd?: string // 결제방법코드
  billAutoPublTargetYn: boolean // 계산서자동발행대상여부
  gccStmtMethodCd: string // GCC명세서방법코드   -> Cell정산방식
  spcmPickupMethodCd?: string // 검체픽업방법코드
  gcgPickupPicEmpNo?: string // GCG픽업담당자사원번호  -> Genome 수거 담당자 user 기본역할=수거
  outamtWritingYn: boolean //미수금표기여부
  // 해외거래처정보
  frgnAcctYn: boolean // 해외거래처여부
  natnCd: string // 국가코드
  useLangCd: string // 사용언어코드
  crcyCd: string // 통화코드
  // 기타
  custGradeCd?: string // 고객등급코드
  branchCd?: string // 지사코드
  hpUrl?: string // 홈페이지URL
  taxDivCd: string // 세금구분코드
  rprsAcctBillCombPublYn: boolean // 대표계정계산서통합발행여부
  truncUnitCd?: string // 절사단위코드
  invcEmailRecpYn: boolean // 인보이스이메일수신여부
  invcRecpEmailAddr?: string // 인보이스수신이메일주소
  sotOutputYn: boolean // SOT출력여부
  sotOutputQnty: number // Int             // SOT출력수량
  rstNtcnRecpYn: boolean // 결과알림수신여부
  rstNtcnRecpEmailAddr?: string // 결과알림수신이메일주소
  reqMethodCd?: string // 의뢰메소드(방법)코드
  reqIfTypeCd?: string // 의뢰연동유형코드
  excelReqProcCd?: string // 엑셀의뢰 처리방식코드
  atchFileGrupId?: string // 첨부파일그룹아이디
  reqPossTstLimitYn?: boolean // 의뢰가능검사제한여부
  updateReason?: string // 변경사유 (이력 기록용)
  // 테이블공통
  creator: string // 생성자
  createDtime: string // LocalDateTime     // 생성일시
  updater: string // 수정자
  updateDtime: string // LocalDateTime      // 수정일시
}
// Fields that can be written by the client
type CustMutableData = Omit<
  CustResponse,
  'custMstId' | 'creator' | 'createDtime' | 'updater' | 'updateDtime'
>

// 고객등록, response 와 분리
type CustRegisterCommand = CustMutableData

// 고객수정
type CustUpdateCommand = { custMstId: string } & Partial<CustMutableData>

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
  regStartDt?: string | null
  regEndDt?: string | null
  empUserIdNm?: string
  empUserId?: string
  custDivCd?: string
  asrtCd?: string
  medicalSubj?: string
  bizrno?: string
  careInstNo?: string
  cntrStartDt?: string | null
  cntrEndDt?: string | null
  cntrEndStartDt?: string | null
  cntrEndEndDt?: string | null
  recntrMonth?: string
  frgnAcctYn?: boolean | null
  studyProjCustYn?: boolean | null
  sapCustCd?: string
  custTypeCd?: string
}

// 고객 자동완성 searchParam
type CustAutoCompleteSearchParam = {
  custCdNm?: string
  rprsCustCdNm?: string
  directAcctCdNm?: string
  billPublYn?: boolean
  custStatCds?: string[]
}

type CustCdNmAutoCompleteResponse = {
  custMstId: string | undefined
  telNo: string | undefined
  custCd?: string
  custNm?: string
  branchBcd?: string
  crcyCd?: string
  barcodeStartNo?: string
  barcodeEndNo?: string
  addtaxInclYn?: boolean
}

// 내 고객 기본정보 (엑셀의뢰등록용)
type MyCustBasicResponse = {
  custCd: string
  custNm: string
  directAcctCd?: string
  telNo?: string
  branchCd?: string
  bzoffiCd?: string
}

type RprsCustCdNmAutoCompleteResponse = {
  rprsCustCd?: string
  rprsCustNm?: string
}

type DirectAcctCdNmAutoCompleteResponse = {
  directAcctCd?: string
  directAcctNm?: string
}

// 영업사원 자동완성 searchParam
type SalsPicInfoAutoCompleteSearchParam = {
  empUserIdNm?: string
}

type SalsPicInfoAutoCompleteResponse = {
  empUserId?: string
  empUserNm?: string
}

type UserSearchParam = {
  basicRoleCd?: string
}

type UserResponse = {
  userId?: string
  userNm?: string
}

export type {
  CustResponse,
  CustRegisterCommand,
  CustUpdateCommand,
  CustListResponse,
  CustSearchParam,
  CustAutoCompleteSearchParam,
  CustCdNmAutoCompleteResponse,
  MyCustBasicResponse,
  DirectAcctCdNmAutoCompleteResponse,
  RprsCustCdNmAutoCompleteResponse,
  SalsPicInfoAutoCompleteSearchParam,
  SalsPicInfoAutoCompleteResponse,
  UserSearchParam,
  UserResponse,
}
